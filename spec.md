# BudgetChef — Product & API Spec (MVP)

## Goal

BudgetChef helps users cook affordable meals using ingredients they already have.

Users input ingredients and receive recipe suggestions that:

- maximize ingredient usage
- minimize additional ingredients
- are simple and relatively inexpensive to prepare

Recipe text returns immediately.  
Dish images generate asynchronously.

---

# Core User Flows

## Pantry Mode (Primary Flow)

User enters ingredients.

Example:

["eggs","rice","spinach","onion"]

Backend generates recipes that:

- prioritize using all ingredients
- otherwise use the most ingredients possible
- minimize additional ingredients

System returns **3–5 recipes**.

Images are generated asynchronously.

---

## Cheap Meal Mode (Future)

User asks for inexpensive meal ideas without providing ingredients.

Recipes are optimized for:

- low cost
- simple ingredients
- relatively healthy meals

(Not required for MVP but included for future direction.)

---

# API

Base path:

/v1

---

# POST /v1/recipes:generate

Generate recipes using user-provided ingredients.

## Request

```json
{
  "ingredients": ["eggs","rice","spinach"],
  "maxResults": 5,
  "preferences": {
    "goal": "use_most_ingredients",
    "maxMissingIngredients": 3
  }
}
```

## Response

```json
{
  "recipes": [
    {
      "id": "rcp_123",
      "title": "Spinach Egg Fried Rice",
      "description": "A quick and inexpensive fried rice using eggs and spinach.",
      "ingredientsUsed": ["eggs","rice","spinach"],
      "missingIngredients": ["soy sauce","garlic"],
      "instructions": [
        "Cook rice",
        "Scramble eggs",
        "Add spinach and combine",
        "Season and serve"
      ],
      "match": {
        "ingredientsUsedCount": 3,
        "missingIngredientsCount": 2
      },
      "image": {
        "status": "pending",
        "url": null
      }
    }
  ]
}
```

---

# GET /v1/recipes/{id}

Fetch a recipe with updated image information.

## Response

```json
{
  "id": "rcp_123",
  "title": "Spinach Egg Fried Rice",
  "description": "A quick and inexpensive fried rice using eggs and spinach.",
  "ingredientsUsed": ["eggs","rice","spinach"],
  "missingIngredients": ["soy sauce","garlic"],
  "instructions": [
    "Cook rice",
    "Scramble eggs",
    "Add spinach and combine",
    "Season and serve"
  ],
  "image": {
    "status": "ready",
    "url": "https://images.budgetchef.ai/rcp_123.jpg"
  }
}
```

Image status values:

- pending
- ready
- failed

---

# Image Generation Pipeline

1. Recipe text generated immediately
2. Image generation runs asynchronously
3. Image stored
4. Recipe record updated with image URL

---

# Ranking Logic

Recipes should be ranked using the following priority:

1. recipes using **all ingredients**
2. recipes using **most ingredients**
3. recipes with **the fewest missing ingredients**
4. recipes with **simpler preparation**

---

# Data Model

Recipe object:

```
Recipe
- id
- title
- description
- ingredientsUsed[]
- missingIngredients[]
- instructions[]
- match
- image
```

Match object:

```
Match
- ingredientsUsedCount
- missingIngredientsCount
```

Image object:

```
Image
- status
- url
```

---

# Error Schema

All API errors should follow this structure.

```json
{
  "error": {
    "code": "INVALID_REQUEST",
    "message": "ingredients must not be empty"
  }
}
```

---

# Backend Architecture

Technology stack:

- Kotlin
- Spring Boot
- Gradle

Layering structure:

```
controller
service
model
repository
```

Controllers should remain thin.

Business logic belongs in services.

---

# Non-Goals for MVP

Not included in the first release:

- grocery store integrations
- user authentication
- social features
- nutrition analysis
- pantry tracking
- camera ingredient recognition