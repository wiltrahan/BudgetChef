import SwiftUI

struct RecipeDetailView: View {
    let recipe: Recipe

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                imageSection

                Text(recipe.title)
                    .font(.largeTitle)
                    .fontWeight(.bold)

                Text(recipe.description)
                    .font(.body)
                    .foregroundStyle(.secondary)

                detailSection(title: "Ingredients Used") {
                    ForEach(recipe.ingredientsUsed, id: \.self) { ingredient in
                        Text("• \(ingredient)")
                    }
                }

                detailSection(title: "Missing Ingredients") {
                    if recipe.missingIngredients.isEmpty {
                        Text("• None")
                    } else {
                        ForEach(recipe.missingIngredients, id: \.self) { ingredient in
                            Text("• \(ingredient)")
                        }
                    }
                }

                detailSection(title: "Instructions") {
                    ForEach(Array(recipe.instructions.enumerated()), id: \.offset) { index, instruction in
                        Text("\(index + 1). \(instruction)")
                    }
                }
            }
            .padding()
        }
        .navigationTitle("Recipe")
        .navigationBarTitleDisplayMode(.inline)
    }

    private var imageSection: some View {
        Group {
            if recipe.image.status == "ready", let imageURLString = recipe.image.url, let imageURL = URL(string: imageURLString) {
                AsyncImage(url: imageURL) { phase in
                    switch phase {
                    case .empty:
                        ProgressView()
                            .frame(maxWidth: .infinity, minHeight: 200)
                    case .success(let image):
                        image
                            .resizable()
                            .scaledToFill()
                            .frame(maxWidth: .infinity, minHeight: 200, maxHeight: 220)
                            .clipped()
                    case .failure:
                        placeholderImage
                    @unknown default:
                        placeholderImage
                    }
                }
            } else {
                placeholderImage
            }
        }
        .frame(maxWidth: .infinity)
        .clipShape(RoundedRectangle(cornerRadius: 14))
    }

    private var placeholderImage: some View {
        RoundedRectangle(cornerRadius: 14)
            .fill(Color(.systemGray5))
            .frame(maxWidth: .infinity, minHeight: 200, maxHeight: 220)
            .overlay(
                Text("Image pending")
                    .foregroundStyle(.secondary)
            )
    }

    private func detailSection<Content: View>(title: String, @ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title)
                .font(.headline)
            content()
                .font(.body)
        }
    }
}
