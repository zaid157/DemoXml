//
//  DatabaseManager.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import Foundation
import sharedKit

class DatabaseManager {
    static let shared = DatabaseManager()

    private let fileManager = FileManager.default
    private let documentsDirectory: URL

    private init() {
        documentsDirectory = fileManager.urls(for: .documentDirectory, in: .userDomainMask)[0]
        print("Database directory: \(documentsDirectory.path)")
    }

    // MARK: - Generic Save/Load Methods

    private func save<T: Codable>(_ items: [T], to filename: String) {
        let fileURL = documentsDirectory.appendingPathComponent(filename)

        do {
            let data = try JSONEncoder().encode(items)
            try data.write(to: fileURL)
            print("Successfully saved \(items.count) items to \(filename)")
        } catch {
            print("Error saving to \(filename): \(error)")
        }
    }

    private func load<T: Codable>(from filename: String) -> [T] {
        let fileURL = documentsDirectory.appendingPathComponent(filename)

        guard fileManager.fileExists(atPath: fileURL.path) else {
            print("File \(filename) does not exist")
            return []
        }

        do {
            let data = try Data(contentsOf: fileURL)
            let items = try JSONDecoder().decode([T].self, from: data)
            print("Successfully loaded \(items.count) items from \(filename)")
            return items
        } catch {
            print("Error loading from \(filename): \(error)")
            return []
        }
    }

    private func delete(filename: String) {
        let fileURL = documentsDirectory.appendingPathComponent(filename)

        if fileManager.fileExists(atPath: fileURL.path) {
            do {
                try fileManager.removeItem(at: fileURL)
                print("Successfully deleted \(filename)")
            } catch {
                print("Error deleting \(filename): \(error)")
            }
        }
    }

    // MARK: - Posts Methods

    func savePosts(_ posts: [Post]) {
        save(posts, to: "posts.json")
    }

    func getAllPosts() -> [Post] {
        return load(from: "posts.json")
    }

    func deleteAllPosts() {
        delete(filename: "posts.json")
    }

    // MARK: - Users Methods

    func saveUsers(_ users: [User]) {
        save(users, to: "users.json")
    }

    func getAllUsers() -> [User] {
        return load(from: "users.json")
    }

    func deleteAllUsers() {
        delete(filename: "users.json")
    }

    // MARK: - Photos Methods

    func savePhotos(_ photos: [Photo]) {
        // Limit to 100 photos for performance
        let limitedPhotos = Array(photos.prefix(100))
        save(limitedPhotos, to: "photos.json")
    }

    func getAllPhotos() -> [Photo] {
        return load(from: "photos.json")
    }

    func deleteAllPhotos() {
        delete(filename: "photos.json")
    }

    // MARK: - Comments Methods

    func saveComments(_ comments: [Comment]) {
        // Limit to 200 comments for performance
        let limitedComments = Array(comments.prefix(200))
        save(limitedComments, to: "comments.json")
    }

    func getAllComments() -> [Comment] {
        return load(from: "comments.json")
    }

    func deleteAllComments() {
        delete(filename: "comments.json")
    }

    // MARK: - Albums Methods

    func saveAlbums(_ albums: [Album]) {
        // Custom implementation for Kotlin Album objects
        let albumData = albums.map { album in
            return [
                "id": album.id,
                "userId": album.userId,
                "title": album.title
            ] as [String : Any]
        }

        let fileURL = documentsDirectory.appendingPathComponent("albums.json")
        do {
            let data = try JSONSerialization.data(withJSONObject: albumData, options: [.prettyPrinted])
            try data.write(to: fileURL)
            print("Successfully saved \(albums.count) albums to albums.json")
        } catch {
            print("Error saving albums: \(error)")
        }
    }

    func getAllAlbums() -> [Album] {
        // Custom implementation for Kotlin Album objects
        let fileURL = documentsDirectory.appendingPathComponent("albums.json")

        guard fileManager.fileExists(atPath: fileURL.path) else {
            print("File albums.json does not exist")
            return []
        }

        do {
            let data = try Data(contentsOf: fileURL)
            guard let albumData = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
                return []
            }

            let albums = albumData.compactMap { dict -> Album? in
                guard let id = dict["id"] as? Int32,
                      let userId = dict["userId"] as? Int32,
                      let title = dict["title"] as? String else {
                    return nil
                }
                return Album(id: id, userId: userId, title: title)
            }

            print("Successfully loaded \(albums.count) albums from albums.json")
            return albums
        } catch {
            print("Error loading albums: \(error)")
            return []
        }
    }

    func deleteAllAlbums() {
        delete(filename: "albums.json")
    }

    // MARK: - Todos Methods

    func saveTodos(_ todos: [Todo]) {
        save(todos, to: "todos.json")
    }

    func getAllTodos() -> [Todo] {
        return load(from: "todos.json")
    }

    func deleteAllTodos() {
        delete(filename: "todos.json")
    }
}
