//
//  PostsView.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import SwiftUI

struct PostsView: View {
    @State private var posts: [Post] = []
    @State private var isLoading = false
    @State private var statusMessage = "Tap 'Fetch from API' to load posts"
    @State private var showError = false
    @State private var errorMessage = ""

    var body: some View {
        VStack(spacing: 16) {
            HStack(spacing: 12) {
                Button(action: fetchFromAPI) {
                    Text("Fetch from API")
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.blue)
                        .foregroundColor(.white)
                        .cornerRadius(10)
                }
                .disabled(isLoading)

                Button(action: loadFromDatabase) {
                    Text("Load from DB")
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.green)
                        .foregroundColor(.white)
                        .cornerRadius(10)
                }
                .disabled(isLoading)
            }
            .padding(.horizontal)

            Text(statusMessage)
                .font(.subheadline)
                .foregroundColor(.gray)
                .multilineTextAlignment(.center)
                .padding(.horizontal)

            if isLoading {
                ProgressView()
                    .scaleEffect(1.5)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                List(posts) { post in
                    PostRowView(post: post)
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("Posts")
        .alert("Error", isPresented: $showError) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(errorMessage)
        }
    }

    private func fetchFromAPI() {
        isLoading = true
        statusMessage = "Fetching posts from API..."

        Task {
            do {
                let fetchedPosts = try await APIService.shared.fetchPosts()

                await MainActor.run {
                    // Save to database
                    DatabaseManager.shared.savePosts(fetchedPosts)

                    // Update UI
                    posts = fetchedPosts
                    statusMessage = "Fetched \(fetchedPosts.count) posts successfully!"
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    statusMessage = "Error fetching posts"
                    errorMessage = error.localizedDescription
                    showError = true
                    isLoading = false
                }
            }
        }
    }

    private func loadFromDatabase() {
        isLoading = true
        statusMessage = "Loading posts from database..."

        Task {
            await MainActor.run {
                let dbPosts = DatabaseManager.shared.getAllPosts()

                if dbPosts.isEmpty {
                    statusMessage = "No posts in database. Fetch from API first."
                } else {
                    posts = dbPosts
                    statusMessage = "Loaded \(dbPosts.count) posts from database"
                }
                isLoading = false
            }
        }
    }
}

struct PostRowView: View {
    let post: Post

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Post #\(post.id)")
                .font(.caption)
                .fontWeight(.bold)
                .foregroundColor(.blue)

            Text(post.title)
                .font(.headline)
                .fontWeight(.bold)

            Text(post.body)
                .font(.body)
                .foregroundColor(.secondary)

            Text("User ID: \(post.userId)")
                .font(.caption)
                .foregroundColor(.green)
        }
        .padding(.vertical, 8)
    }
}
