import Foundation

struct GenerateRecipesResponse: Codable {
    let recipes: [Recipe]
}

struct Recipe: Codable, Identifiable {
    let id: String
    let title: String
    let description: String
    let ingredientsUsed: [String]
    let missingIngredients: [String]
    let instructions: [String]
    let match: RecipeMatch
    let image: RecipeImage
}

struct RecipeMatch: Codable {
    let ingredientsUsedCount: Int
    let missingIngredientsCount: Int
}

struct RecipeImage: Codable {
    let status: String
    let url: String?
}

struct GenerateRecipesRequest: Codable {
    let ingredients: [String]
    let maxResults: Int
    let preferences: Preferences

    struct Preferences: Codable {
        let goal: String
        let maxMissingIngredients: Int
    }
}

struct APIErrorResponse: Codable {
    let error: APIError

    struct APIError: Codable {
        let code: String
        let message: String
    }
}
