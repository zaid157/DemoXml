//
//  TodosView.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import SwiftUI

struct TodosView: View {
    @State private var todos: [Todo] = []
    @State private var isLoading = false
    @State private var statusMessage = "Tap 'Fetch from API' to load todos"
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
                List(todos) { todo in
                    TodoRowView(todo: todo)
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("Todos")
        .alert("Error", isPresented: $showError) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(errorMessage)
        }
    }

    private func fetchFromAPI() {
        isLoading = true
        statusMessage = "Fetching todos from API..."

        Task {
            do {
                let fetchedTodos = try await APIService.shared.fetchTodos()

                await MainActor.run {
                    // Save to database
                    DatabaseManager.shared.saveTodos(fetchedTodos)

                    // Update UI
                    todos = fetchedTodos
                    statusMessage = "Fetched \(fetchedTodos.count) todos successfully!"
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    statusMessage = "Error fetching todos"
                    errorMessage = error.localizedDescription
                    showError = true
                    isLoading = false
                }
            }
        }
    }

    private func loadFromDatabase() {
        isLoading = true
        statusMessage = "Loading todos from database..."

        Task {
            await MainActor.run {
                let dbTodos = DatabaseManager.shared.getAllTodos()

                if dbTodos.isEmpty {
                    statusMessage = "No todos in database. Fetch from API first."
                } else {
                    todos = dbTodos
                    statusMessage = "Loaded \(dbTodos.count) todos from database"
                }
                isLoading = false
            }
        }
    }
}

struct TodoRowView: View {
    let todo: Todo

    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: todo.completed ? "checkmark.circle.fill" : "circle")
                .foregroundColor(todo.completed ? .green : .gray)
                .font(.title2)

            VStack(alignment: .leading, spacing: 8) {
                Text("Todo #\(todo.id)")
                    .font(.caption)
                    .fontWeight(.bold)
                    .foregroundColor(.blue)

                Text(todo.title)
                    .font(.headline)
                    .fontWeight(.bold)

                Text("User ID: \(todo.userId)")
                    .font(.caption)
                    .foregroundColor(.green)

                Text(todo.completed ? "Completed" : "Not Completed")
                    .font(.caption)
                    .foregroundColor(todo.completed ? .green : .orange)
            }
        }
        .padding(.vertical, 8)
    }
}
