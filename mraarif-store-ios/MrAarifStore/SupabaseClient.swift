import Foundation

// Android data/supabase/SupabaseClient.kt ka Swift version.
// Sirf Foundation URLSession — koi external dependency nahi.

enum SupabaseError: LocalizedError {
    case invalidURL(String)
    case http(status: Int, body: String)
    case decoding(String)

    var errorDescription: String? {
        switch self {
        case .invalidURL(let url): return "Invalid URL: \(url)"
        case .http(let status, let body): return "Supabase error \(status): \(body)"
        case .decoding(let message): return "Decode error: \(message)"
        }
    }

    /// Server ke error body me koi text hai ya nahi (auth error mapping ke liye).
    func bodyContains(_ text: String) -> Bool {
        if case .http(_, let body) = self {
            return body.localizedCaseInsensitiveContains(text)
        }
        return false
    }
}

final class SupabaseClient {
    static let shared = SupabaseClient()

    private let session: URLSession
    private let lock = NSLock()
    private var _accessToken: String?

    /// Login ke baad AuthManager ye set karta hai.
    /// Nil ho to Authorization me publishable (anon) key jaati hai — Android jaisa.
    var accessToken: String? {
        get { lock.lock(); defer { lock.unlock() }; return _accessToken }
        set { lock.lock(); defer { lock.unlock() }; _accessToken = newValue }
    }

    init() {
        let config = URLSessionConfiguration.default
        config.timeoutIntervalForRequest = 15
        config.timeoutIntervalForResource = 30
        session = URLSession(configuration: config)
    }

    // MARK: - Core request

    /// endpoint "/rest/v1/..." ya "/auth/v1/..." jaisa path, ya full URL.
    func request(
        _ endpoint: String,
        method: String = "GET",
        body: Data? = nil,
        extraHeaders: [String: String] = [:]
    ) async throws -> Data {
        let urlString = endpoint.hasPrefix("http") ? endpoint : Config.supabaseURL + endpoint
        guard let url = URL(string: urlString) else {
            throw SupabaseError.invalidURL(urlString)
        }
        var req = URLRequest(url: url)
        req.httpMethod = method
        req.setValue(Config.supabaseAnonKey, forHTTPHeaderField: "apikey")
        req.setValue("Bearer \(accessToken ?? Config.supabaseAnonKey)",
                     forHTTPHeaderField: "Authorization")
        req.setValue("application/json", forHTTPHeaderField: "Accept")
        if body != nil {
            req.setValue("application/json; charset=utf-8", forHTTPHeaderField: "Content-Type")
            req.httpBody = body
        }
        for (key, value) in extraHeaders {
            req.setValue(value, forHTTPHeaderField: key)
        }

        let (data, response) = try await session.data(for: req)
        let status = (response as? HTTPURLResponse)?.statusCode ?? 0
        if status == 401, accessToken != nil,
           !endpoint.contains("/auth/v1/") {
            // User JWT expire ho gaya hoga: anon key se ek baar retry
            // karo taaki login hote hue bhi data band na ho jaye.
            // Auth endpoints par retry nahi (wahan 401 asli error hai).
            var retry = req
            retry.setValue("Bearer \(Config.supabaseAnonKey)",
                           forHTTPHeaderField: "Authorization")
            if let (retryData, retryResponse) = try? await session.data(for: retry),
               (200..<300).contains((retryResponse as? HTTPURLResponse)?.statusCode ?? 0) {
                return retryData
            }
        }
        guard (200..<300).contains(status) else {
            throw SupabaseError.http(status: status,
                                     body: String(data: data, encoding: .utf8) ?? "")
        }
        return data
    }

    func get(_ endpoint: String) async throws -> Data {
        try await request(endpoint, method: "GET")
    }

    func post(_ endpoint: String, jsonBody: Data) async throws -> Data {
        try await request(endpoint, method: "POST", body: jsonBody)
    }

    // MARK: - Generic table CRUD (PostgREST)

    /// SELECT: query Android jaisi, e.g. "select=*&order=timestamp.desc"
    func select<T: Decodable>(_ table: String, query: String = "select=*") async throws -> [T] {
        let data = try await get("/rest/v1/\(table)?\(query)")
        do {
            return try JSONDecoder().decode([T].self, from: data)
        } catch {
            throw SupabaseError.decoding("\(table): \(error.localizedDescription)")
        }
    }

    /// INSERT (nayi row; duplicate PK par error aayega)
    @discardableResult
    func insert<T: Encodable>(_ table: String, _ value: T) async throws -> Data {
        try await request("/rest/v1/\(table)", method: "POST",
                          body: try JSONEncoder().encode(value),
                          extraHeaders: ["Prefer": "return=representation"])
    }

    /// UPSERT (Android client.upsert jaisa: merge-duplicates)
    @discardableResult
    func upsert<T: Encodable>(_ table: String, _ value: T) async throws -> Data {
        try await request("/rest/v1/\(table)", method: "POST",
                          body: try JSONEncoder().encode(value),
                          extraHeaders: ["Prefer": "resolution=merge-duplicates,return=representation"])
    }

    /// UPDATE: query e.g. "id=eq.abc"
    @discardableResult
    func update<T: Encodable>(_ table: String, query: String, _ value: T) async throws -> Data {
        try await request("/rest/v1/\(table)?\(query)", method: "PATCH",
                          body: try JSONEncoder().encode(value),
                          extraHeaders: ["Prefer": "return=representation"])
    }

    /// DELETE: query e.g. "id=eq.abc"
    func delete(_ table: String, query: String) async throws {
        _ = try await request("/rest/v1/\(table)?\(query)", method: "DELETE")
    }

    // MARK: - KV sync (app_sync_data table, Android saveKv/getKv)

    private struct KvRow<T: Decodable>: Decodable {
        var value: T
    }

    func saveKv<T: Encodable>(_ key: String, _ value: T) async throws {
        // Encodable ko Codable row me wrap karne ke liye JSON round-trip
        let valueData = try JSONEncoder().encode(value)
        let jsonObject = try JSONSerialization.jsonObject(with: valueData)
        let payload: [String: Any] = ["key": key, "value": jsonObject]
        let body = try JSONSerialization.data(withJSONObject: payload)
        _ = try await request("/rest/v1/app_sync_data", method: "POST", body: body,
                              extraHeaders: ["Prefer": "resolution=merge-duplicates,return=representation"])
    }

    func getKv<T: Decodable>(_ key: String, as type: T.Type) async -> T? {
        guard let rows: [KvRow<T>] = try? await select(
            "app_sync_data", query: "key=eq.\(key)&select=value"
        ) else { return nil }
        return rows.first?.value
    }

    // MARK: - Health

    func testConnection() async -> (Bool, String) {
        do {
            _ = try await get("/auth/v1/settings")
            return (true, "Connected to Supabase (\(Config.supabaseURL))")
        } catch let error as SupabaseError {
            if case .http(let status, _) = error, [200, 400, 401].contains(status) {
                return (true, "Connected to Supabase (\(Config.supabaseURL))")
            }
            return (false, error.localizedDescription)
        } catch {
            return (false, error.localizedDescription)
        }
    }
}
