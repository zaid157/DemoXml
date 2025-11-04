//
//  PhotosView.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import SwiftUI

struct PhotosView: View {
    @State private var photos: [Photo] = []
    @State private var isLoading = false
    @State private var statusMessage = "Tap 'Fetch from API' to load photos"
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
                List(photos) { photo in
                    PhotoRowView(photo: photo)
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("Photos")
        .alert("Error", isPresented: $showError) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(errorMessage)
        }
    }

    private func fetchFromAPI() {
        isLoading = true
        statusMessage = "Fetching photos from API..."

        Task {
            do {
                let fetchedPhotos = try await APIService.shared.fetchPhotos()

                await MainActor.run {
                    // Save to database (limited to 100)
                    DatabaseManager.shared.savePhotos(fetchedPhotos)

                    // Update UI with limited photos
                    let limitedPhotos = Array(fetchedPhotos.prefix(100))
                    photos = limitedPhotos
                    statusMessage = "Fetched \(limitedPhotos.count) photos successfully!"
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    statusMessage = "Error fetching photos"
                    errorMessage = error.localizedDescription
                    showError = true
                    isLoading = false
                }
            }
        }
    }

    private func loadFromDatabase() {
        isLoading = true
        statusMessage = "Loading photos from database..."

        Task {
            await MainActor.run {
                let dbPhotos = DatabaseManager.shared.getAllPhotos()

                if dbPhotos.isEmpty {
                    statusMessage = "No photos in database. Fetch from API first."
                } else {
                    photos = dbPhotos
                    statusMessage = "Loaded \(dbPhotos.count) photos from database"
                }
                isLoading = false
            }
        }
    }
}

struct PhotoRowView: View {
    let photo: Photo

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Photo #\(photo.id)")
                .font(.caption)
                .fontWeight(.bold)
                .foregroundColor(.blue)

            Text(photo.title)
                .font(.headline)
                .fontWeight(.bold)

            Text("Album ID: \(photo.albumId)")
                .font(.caption)
                .foregroundColor(.green)

            Text(photo.url)
                .font(.caption)
                .foregroundColor(.secondary)
                .lineLimit(2)
        }
        .padding(.vertical, 8)
    }
}
