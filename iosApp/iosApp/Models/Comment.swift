//
//  Comment.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import Foundation

struct Comment: Codable, Identifiable {
    let id: Int
    let postId: Int
    let name: String
    let email: String
    let body: String
}
