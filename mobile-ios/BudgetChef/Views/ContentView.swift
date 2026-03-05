import SwiftUI

struct ContentView: View {
    @StateObject private var viewModel = RecipesViewModel()

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 16) {
                Text("BudgetChef")
                    .font(.largeTitle)
                    .fontWeight(.bold)

                ingredientInputSection

                ingredientsChipsSection

                findRecipesButton

                if let errorMessage = viewModel.errorMessage {
                    Text(errorMessage)
                        .foregroundStyle(.red)
                        .font(.subheadline)
                }

                recipesSection
            }
            .padding()
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private var ingredientInputSection: some View {
        HStack(spacing: 8) {
            TextField("Enter ingredient", text: $viewModel.ingredientInput)
                .textFieldStyle(.roundedBorder)
                .autocorrectionDisabled()
                .textInputAutocapitalization(.never)
                .submitLabel(.done)
                .onSubmit {
                    viewModel.addIngredientsFromInput()
                }

            Button("Add") {
                viewModel.addIngredientsFromInput()
            }
            .buttonStyle(.bordered)
            .disabled(viewModel.ingredientInput.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || viewModel.isLoading)
        }
    }

    private var ingredientsChipsSection: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(Array(viewModel.ingredients.enumerated()), id: \.offset) { index, ingredient in
                    IngredientChip(title: ingredient) {
                        viewModel.removeIngredient(at: index)
                    }
                }
            }
            .padding(.vertical, 4)
        }
    }

    private var findRecipesButton: some View {
        Button {
            Task {
                await viewModel.findRecipes()
            }
        } label: {
            HStack(spacing: 8) {
                if viewModel.isLoading {
                    ProgressView()
                        .controlSize(.small)
                }
                Text("Find Recipes")
            }
            .frame(maxWidth: .infinity)
        }
        .buttonStyle(.borderedProminent)
        .disabled(!viewModel.canFindRecipes)
    }

    private var recipesSection: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 12) {
                ForEach(viewModel.recipes) { recipe in
                    NavigationLink(destination: RecipeDetailView(recipe: recipe)) {
                        RecipeCard(recipe: recipe)
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.vertical, 4)
        }
    }
}

private struct IngredientChip: View {
    let title: String
    let onRemove: () -> Void

    var body: some View {
        HStack(spacing: 6) {
            Text(title)
                .font(.footnote)
            Button {
                onRemove()
            } label: {
                Image(systemName: "xmark")
                    .font(.caption)
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Remove \(title)")
        }
        .padding(.horizontal, 10)
        .padding(.vertical, 6)
        .background(Color(.secondarySystemBackground))
        .clipShape(Capsule())
    }
}

private struct RecipeCard: View {
    let recipe: Recipe

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(recipe.title)
                .font(.headline)

            Text(recipe.description)
                .font(.subheadline)
                .foregroundStyle(.secondary)

            Text("Ingredients used: \(joined(recipe.ingredientsUsed))")
                .font(.footnote)

            Text("Missing ingredients: \(joined(recipe.missingIngredients))")
                .font(.footnote)

            Text("Match score: \(recipe.match.ingredientsUsedCount)")
                .font(.footnote)
                .fontWeight(.semibold)
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.secondarySystemBackground))
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }

    private func joined(_ items: [String]) -> String {
        items.isEmpty ? "None" : items.joined(separator: ", ")
    }
}

#Preview {
    ContentView()
}
