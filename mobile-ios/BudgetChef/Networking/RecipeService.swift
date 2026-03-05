import Foundation

struct RecipeService {
    private let endpoint = URL(string: "http://localhost:8080/v1/recipes:generate")!

    func generateRecipes(ingredients: [String]) async throws -> [Recipe] {
        let body = GenerateRecipesRequest(
            ingredients: ingredients,
            maxResults: 5,
            preferences: .init(goal: "use_most_ingredients", maxMissingIngredients: 3)
        )

        var request = URLRequest(url: endpoint)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONEncoder().encode(body)

        let (data, response) = try await URLSession.shared.data(for: request)

        guard let httpResponse = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }

        guard (200 ..< 300).contains(httpResponse.statusCode) else {
            if let apiError = try? JSONDecoder().decode(APIErrorResponse.self, from: data) {
                throw NSError(
                    domain: "RecipeService",
                    code: httpResponse.statusCode,
                    userInfo: [NSLocalizedDescriptionKey: apiError.error.message]
                )
            }

            throw NSError(
                domain: "RecipeService",
                code: httpResponse.statusCode,
                userInfo: [NSLocalizedDescriptionKey: "Request failed with status code \(httpResponse.statusCode)."]
            )
        }

        let decoded = try JSONDecoder().decode(GenerateRecipesResponse.self, from: data)
        return decoded.recipes
    }
}
