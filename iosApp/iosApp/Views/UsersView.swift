//
//  UsersView.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import SwiftUI

struct UsersView: View {
    @State private var users: [User] = []
    @State private var isLoading = false
    @State private var statusMessage = "Tap 'Fetch from API' to load users"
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
                List(users) { user in
                    UserRowView(user: user)
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("Users")
        .alert("Error", isPresented: $showError) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(errorMessage)
        }
    }

    private func fetchFromAPI() {
        isLoading = true
        statusMessage = "Fetching users from API..."

        Task {
            do {
                let fetchedUsers = try await APIService.shared.fetchUsers()

                await MainActor.run {
                    // Save to database
                    DatabaseManager.shared.saveUsers(fetchedUsers)

                    // Update UI
                    users = fetchedUsers
                    statusMessage = "Fetched \(fetchedUsers.count) users successfully!"
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    statusMessage = "Error fetching users"
                    errorMessage = error.localizedDescription
                    showError = true
                    isLoading = false
                }
            }
        }
    }

    private func loadFromDatabase() {
        isLoading = true
        statusMessage = "Loading users from database..."

        Task {
            await MainActor.run {
                let dbUsers = DatabaseManager.shared.getAllUsers()

                if dbUsers.isEmpty {
                    statusMessage = "No users in database. Fetch from API first."
                } else {
                    users = dbUsers
                    statusMessage = "Loaded \(dbUsers.count) users from database"
                }
                isLoading = false
            }
        }
    }
}

struct UserRowView: View {
    let user: User

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("User #\(user.id)")
                .font(.caption)
                .fontWeight(.bold)
                .foregroundColor(.blue)

            Text(user.name)
                .font(.headline)
                .fontWeight(.bold)

            Text("@\(user.username)")
                .font(.body)
                .foregroundColor(.secondary)

            Text(user.email)
                .font(.body)
                .foregroundColor(.blue)

            Text(user.phone)
                .font(.body)
                .foregroundColor(.secondary)

            Text(user.website)
                .font(.caption)
                .foregroundColor(.purple)
        }
        .padding(.vertical, 8)
    }
}
