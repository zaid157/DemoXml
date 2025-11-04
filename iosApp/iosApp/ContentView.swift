//
//  ContentView.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import SwiftUI

struct ContentView: View {
    var body: some View {
        TabView {
            NavigationView {
                PostsView()
            }
            .tabItem {
                Label("Posts", systemImage: "doc.text.fill")
            }

            NavigationView {
                UsersView()
            }
            .tabItem {
                Label("Users", systemImage: "person.fill")
            }

            NavigationView {
                PhotosView()
            }
            .tabItem {
                Label("Photos", systemImage: "photo.fill")
            }

            NavigationView {
                CommentsView()
            }
            .tabItem {
                Label("Comments", systemImage: "bubble.left.and.bubble.right.fill")
            }

            NavigationView {
                AlbumsView()
            }
            .tabItem {
                Label("Albums", systemImage: "rectangle.stack.fill")
            }

            NavigationView {
                TodosView()
            }
            .tabItem {
                Label("Todos", systemImage: "checklist")
            }
        }
    }
}

#Preview {
    ContentView()
}
