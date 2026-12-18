import SwiftUI

// Course tab (Android StudentScreen COURSES): category chips with counts,
// search, course cards grid. StudentCoursesListView Home ke "All" se bhi
// push hota hai (nested NavigationStack na bane isliye alag rakha hai).

struct CoursesView: View {
    var body: some View {
        NavigationStack {
            StudentCoursesListView()
        }
        .studentTheme()
    }
}

struct StudentCoursesListView: View {
    @EnvironmentObject private var repository: StoreRepository
    @State private var searchText = ""
    @State private var selectedCategory = "All"

    private var categoryChips: [(name: String, count: Int)] {
        var chips: [(name: String, count: Int)] = [("All", repository.courses.count)]
        let names = repository.courseCategories.map(\.name)
        let extraNames = Set(repository.courses.map(\.categoryName))
            .subtracting(names)
            .filter { !$0.isEmpty }
        for name in names + extraNames.sorted() {
            let count = repository.courses.filter { matchesCategory($0, name) }.count
            if count > 0 {
                chips.append((name, count))
            }
        }
        return chips
    }

    private func matchesCategory(_ course: Course, _ name: String) -> Bool {
        if course.categoryName == name { return true }
        if let category = repository.courseCategories.first(where: { $0.name == name }) {
            return course.categoryId == category.id
        }
        return false
    }

    private var filteredCourses: [Course] {
        var result = repository.courses
        if selectedCategory != "All" {
            result = result.filter { matchesCategory($0, selectedCategory) }
        }
        let query = searchText.trimmingCharacters(in: .whitespaces).lowercased()
        if !query.isEmpty {
            result = result.filter {
                $0.title.lowercased().contains(query)
                    || $0.categoryName.lowercased().contains(query)
                    || $0.description.lowercased().contains(query)
            }
        }
        return result
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                StudentSearchField(text: $searchText,
                                   placeholder: "Search courses & lessons…")
                    .padding(.horizontal, 16)
                    .padding(.top, 8)

                StudentCategoryChips(categories: categoryChips,
                                     selected: $selectedCategory)

                if repository.isRefreshing && repository.courses.isEmpty {
                    StudentLoadingRow()
                } else if filteredCourses.isEmpty {
                    StudentEmptyState(
                        systemImage: "play.rectangle.fill",
                        title: searchText.isEmpty
                            ? "Abhi koi course available nahi hai"
                            : "No results found for '\(searchText)'",
                        detail: "Neeche kheench kar refresh karo."
                    )
                } else {
                    LazyVGrid(
                        columns: [GridItem(.flexible(), spacing: 12),
                                  GridItem(.flexible(), spacing: 12)],
                        spacing: 12
                    ) {
                        ForEach(filteredCourses) { course in
                            NavigationLink {
                                StudentCourseDetailView(course: course)
                            } label: {
                                StudentCourseCard(course: course)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                }

                if let error = repository.lastError, repository.courses.isEmpty {
                    Text(error)
                        .font(.footnote)
                        .foregroundStyle(AppTheme.accentCoral)
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity)
                        .padding(.horizontal, 24)
                }
            }
            .padding(.bottom, 24)
        }
        .background(AppTheme.background)
        .navigationTitle("Course")
        .refreshable {
            await repository.refresh()
        }
    }
}
