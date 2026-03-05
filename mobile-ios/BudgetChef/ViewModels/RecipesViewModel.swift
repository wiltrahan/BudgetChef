import Foundation
import SwiftUI
import Combine

@MainActor
final class RecipesViewModel: ObservableObject {
    @Published var ingredientInput = ""
    @Published var ingredients: [String] = []
    @Published var recipes: [Recipe] = []
    @Published var isLoading = false
    @Published var errorMessage: String?

    private let recipeService: RecipeService

    init(recipeService: RecipeService = RecipeService()) {
        self.recipeService = recipeService
    }

    var canFindRecipes: Bool {
        !ingredients.isEmpty && !isLoading
    }

    func addIngredientsFromInput() {
        let parsed = ingredientInput
            .split(separator: ",")
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }

        guard !parsed.isEmpty else {
            return
        }

        ingredients.append(contentsOf: parsed)
        ingredientInput = ""
    }

    func removeIngredient(at index: Int) {
        guard ingredients.indices.contains(index) else {
            return
        }

        ingredients.remove(at: index)
    }

    func findRecipes() async {
        guard !ingredients.isEmpty else {
            return
        }

        isLoading = true
        errorMessage = nil

        do {
            recipes = try await recipeService.generateRecipes(ingredients: ingredients)
        } catch {
            recipes = []
            errorMessage = error.localizedDescription
        }

        isLoading = false
    }
}
