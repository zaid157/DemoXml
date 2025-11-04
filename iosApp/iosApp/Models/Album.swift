//
//  Album.swift
//  iosApp
//
//  Created by Mohammad Zaid Aziz on 04/11/25.
//

import Foundation

struct Album: Codable, Identifiable {
    let id: Int
    let userId: Int
    let title: String
}
