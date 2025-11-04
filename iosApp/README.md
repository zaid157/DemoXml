# iOS App - DemoXml

iOS application that fetches data from multiple public APIs (JSONPlaceholder), stores it locally using JSON files, and displays it using SwiftUI.

## Features

- **Multiple API Integration**: Fetches data from JSONPlaceholder API
  - Posts (100 items)
  - Users (10 items)
  - Photos (limited to 100 for performance)

- **Local File Storage**: Persistent storage for offline access using JSON files
  - Posts stored in posts.json
  - Users stored in users.json
  - Photos stored in photos.json

- **SwiftUI Interface**: Modern declarative UI with tab navigation
  - Posts tab
  - Users tab
  - Photos tab

- **Offline Support**: Load previously fetched data from local storage

## Requirements

- Xcode 15.0 or later
- iOS 16.0 or later
- Swift 5.9 or later

## Setup Instructions

### No Dependencies Required! 🎉

This app uses **native iOS frameworks only** - no external packages needed!

1. Open `iosApp.xcodeproj` in Xcode
2. Select a simulator or device (iPhone 15 Pro recommended)
3. Press **Cmd+R** to build and run
4. That's it!

## Project Structure

```
iosApp/
├── iosApp/
│   ├── iosAppApp.swift              # App entry point
│   ├── ContentView.swift            # Main tab view
│   ├── Models/
│   │   ├── Post.swift              # Post model (Codable)
│   │   ├── User.swift              # User model (Codable)
│   │   └── Photo.swift             # Photo model (Codable)
│   ├── Database/
│   │   └── DatabaseManager.swift   # JSON file storage manager
│   ├── Network/
│   │   └── APIService.swift        # API service (URLSession)
│   ├── Views/
│   │   ├── PostsView.swift         # Posts list view
│   │   ├── UsersView.swift         # Users list view
│   │   └── PhotosView.swift        # Photos list view
│   └── Assets.xcassets/            # App assets
└── iosApp.xcodeproj/               # Xcode project file
```

## Architecture

### Models (Codable Structs)
All models are simple Swift structs conforming to `Codable` for JSON encoding/decoding:
- `Post` - id, userId, title, body
- `User` - id, name, username, email, phone, website
- `Photo` - id, albumId, title, url, thumbnailUrl

### Database Layer
- `DatabaseManager.swift` - Singleton class managing file-based storage
  - Saves data as JSON files in Documents directory
  - Generic save/load methods for any Codable type
  - Automatic file management
  - No external dependencies!

### Network Layer
- `APIService.swift` - Async/await based API service
  - `fetchPosts()` - GET /posts
  - `fetchUsers()` - GET /users
  - `fetchPhotos()` - GET /photos
  - Custom error handling with `APIError` enum

### Views (SwiftUI)
- `ContentView.swift` - TabView with 3 tabs
- `PostsView.swift` - Posts list with fetch/load buttons
- `UsersView.swift` - Users list with fetch/load buttons
- `PhotosView.swift` - Photos list with fetch/load buttons

Each view includes:
- Loading states with ProgressView
- Error handling with alerts
- Status messages
- "Fetch from API" button - Downloads and saves to JSON files
- "Load from DB" button - Loads from JSON files (offline mode)

## Usage

### Fetch Data from API
1. Open the app
2. Navigate to any tab (Posts/Users/Photos)
3. Tap **"Fetch from API"** button
4. Wait for data to download
5. Data is automatically saved to JSON files
6. Data is displayed in the list

### Load Data from Storage (Offline)
1. Navigate to any tab
2. Tap **"Load from DB"** button
3. Previously fetched data loads from JSON files
4. Works without internet connection

## API Endpoints

Base URL: `https://jsonplaceholder.typicode.com`

- **Posts**: `/posts` - Returns 100 posts
- **Users**: `/users` - Returns 10 users
- **Photos**: `/photos` - Returns 5000 photos (limited to 100 in app)

## Key Technologies

- **SwiftUI**: Declarative UI framework
- **FileManager**: Native file storage
- **JSONEncoder/JSONDecoder**: JSON serialization
- **URLSession**: Native networking with async/await
- **Codable**: JSON parsing
- **@State**: SwiftUI state management
- **Task**: Swift concurrency

## Storage Location

Data is stored in the app's Documents directory:
- `posts.json` - All posts
- `users.json` - All users
- `photos.json` - Up to 100 photos

The exact path is printed to the Xcode console when the app launches.

## Advantages of This Approach

✅ **Zero Dependencies** - No external packages to install
✅ **Simple & Fast** - Direct file I/O is very efficient
✅ **Easy to Debug** - JSON files are human-readable
✅ **No Setup Required** - Works immediately after opening in Xcode
✅ **Offline First** - Data persists between app launches

## Notes

- Photos are limited to 100 items for performance
- All network calls use Swift's async/await
- Storage directory path is printed to console on launch
- Data is automatically replaced when fetching from API
- The app uses SwiftUI's @State for reactive UI updates
- JSON files are stored in Documents directory

## Troubleshooting

### Build Errors

If you see build errors:
1. Clean Build Folder: **Product → Clean Build Folder** (Cmd+Shift+K)
2. Rebuild: **Product → Build** (Cmd+B)

### Network Errors

If API calls fail:
1. Check internet connection
2. Verify the API endpoints are accessible
3. Check console logs for detailed error messages

### Storage Errors

If data won't load:
1. Check console for file path errors
2. Try fetching from API again
3. Data files are in Documents directory

## License

This is a demo project for learning purposes.
