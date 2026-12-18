import SwiftUI

/// UI phase tak ke liye common placeholder.
/// Har screen ki apni file hai (HomeView.swift waghera) — UI subagent
/// usi file ke andar asli screen banayega, ye component hata sakta hai.
struct PlaceholderView: View {
    let title: String
    let systemImage: String
    var detail: String = "Ye screen UI phase me banegi."

    @EnvironmentObject private var repository: StoreRepository

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 16) {
                    Image(systemName: systemImage)
                        .font(.system(size: 52))
                        .foregroundStyle(AppTheme.brandGradient)
                        .padding(.top, 60)

                    Text(title)
                        .font(.title2.bold())
                        .foregroundStyle(AppTheme.textPrimary)

                    Text(detail)
                        .font(.subheadline)
                        .foregroundStyle(AppTheme.textSecondary)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 32)

                    if repository.isRefreshing {
                        ProgressView("Data load ho raha hai…")
                            .padding(.top, 8)
                    } else if let error = repository.lastError {
                        Text(error)
                            .font(.footnote)
                            .foregroundStyle(AppTheme.accentCoral)
                            .multilineTextAlignment(.center)
                            .padding(.horizontal, 32)
                    }

                    Text("Neeche kheench kar refresh karo (pull to refresh)")
                        .font(.footnote)
                        .foregroundStyle(AppTheme.textMuted)
                        .padding(.top, 24)
                }
                .frame(maxWidth: .infinity)
            }
            .background(AppTheme.background)
            .navigationTitle(title)
            .refreshable {
                await repository.refresh()
            }
        }
    }
}
