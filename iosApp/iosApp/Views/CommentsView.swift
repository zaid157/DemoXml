//
//  CommentsView.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import SwiftUI

struct CommentsView: View {
    @State private var comments: [Comment] = []
    @State private var isLoading = false
    @State private var statusMessage = "Tap 'Fetch from API' to load comments"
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
                List(comments) { comment in
                    CommentRowView(comment: comment)
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("Comments")
        .alert("Error", isPresented: $showError) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(errorMessage)
        }
    }

    private func fetchFromAPI() {
        isLoading = true
        statusMessage = "Fetching comments from API..."

        Task {
            do {
                let fetchedComments = try await APIService.shared.fetchComments()

                await MainActor.run {
                    // Save to database (limited to 200)
                    DatabaseManager.shared.saveComments(fetchedComments)

                    // Update UI
                    let limitedComments = Array(fetchedComments.prefix(200))
                    comments = limitedComments
                    statusMessage = "Fetched \(limitedComments.count) comments successfully!"
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    statusMessage = "Error fetching comments"
                    errorMessage = error.localizedDescription
                    showError = true
                    isLoading = false
                }
            }
        }
    }

    private func loadFromDatabase() {
        isLoading = true
        statusMessage = "Loading comments from database..."

        Task {
            await MainActor.run {
                let dbComments = DatabaseManager.shared.getAllComments()

                if dbComments.isEmpty {
                    statusMessage = "No comments in database. Fetch from API first."
                } else {
                    comments = dbComments
                    statusMessage = "Loaded \(dbComments.count) comments from database"
                }
                isLoading = false
            }
        }
    }
}

struct CommentRowView: View {
    let comment: Comment

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Comment #\(comment.id)")
                .font(.caption)
                .fontWeight(.bold)
                .foregroundColor(.blue)

            Text(comment.name)
                .font(.headline)
                .fontWeight(.bold)

            Text(comment.email)
                .font(.subheadline)
                .foregroundColor(.blue)

            Text(comment.body)
                .font(.body)
                .foregroundColor(.secondary)

            Text("Post ID: \(comment.postId)")
                .font(.caption)
                .foregroundColor(.green)
        }
        .padding(.vertical, 8)
    }
}
