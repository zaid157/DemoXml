//
//  AlbumsView.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import SwiftUI
import sharedKit

struct AlbumsView: View {
    @State private var albums: [Album] = []
    @State private var isLoading = false
    @State private var statusMessage = "Tap 'Fetch from API' to load albums"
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
                List(albums) { album in
                    AlbumRowView(album: album)
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("Albums")
        .alert("Error", isPresented: $showError) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(errorMessage)
        }
    }

    private func fetchFromAPI() {
        isLoading = true
        statusMessage = "Fetching albums from API..."

        Task {
            do {
                let fetchedAlbums = try await APIService.shared.fetchAlbums()

                await MainActor.run {
                    // Save to database
                    DatabaseManager.shared.saveAlbums(fetchedAlbums)

                    // Update UI
                    albums = fetchedAlbums
                    statusMessage = "Fetched \(fetchedAlbums.count) albums successfully!"
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    statusMessage = "Error fetching albums"
                    errorMessage = error.localizedDescription
                    showError = true
                    isLoading = false
                }
            }
        }
    }

    private func loadFromDatabase() {
        isLoading = true
        statusMessage = "Loading albums from database..."

        Task {
            await MainActor.run {
                let dbAlbums = DatabaseManager.shared.getAllAlbums()

                if dbAlbums.isEmpty {
                    statusMessage = "No albums in database. Fetch from API first."
                } else {
                    albums = dbAlbums
                    statusMessage = "Loaded \(dbAlbums.count) albums from database"
                }
                isLoading = false
            }
        }
    }
}

struct AlbumRowView: View {
    let album: Album

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Album #\(album.id)")
                .font(.caption)
                .fontWeight(.bold)
                .foregroundColor(.blue)

            Text(album.title)
                .font(.headline)
                .fontWeight(.bold)

            Text("User ID: \(album.userId)")
                .font(.caption)
                .foregroundColor(.green)
        }
        .padding(.vertical, 8)
    }
}
