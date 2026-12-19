package com.example.fittrack.data.local

object SeedData {

    val starterExercises: List<ExerciseEntity> = listOf(
        // Strength
        ExerciseEntity(name = "Push-ups", category = "Strength", instructions = "Keep core tight and lower chest toward floor, then press back up."),
        ExerciseEntity(name = "Bench Press", category = "Strength", instructions = "Lower bar with control to mid-chest and press to full extension."),
        ExerciseEntity(name = "Dumbbell Shoulder Press", category = "Strength", instructions = "Press dumbbells overhead from shoulder height without arching the lower back."),
        ExerciseEntity(name = "Squats", category = "Strength", instructions = "Sit hips back and down keeping knees aligned with toes; drive up through heels."),
        ExerciseEntity(name = "Goblet Squat", category = "Strength", instructions = "Hold a dumbbell or kettlebell at chest height and squat deeply with upright torso."),
        ExerciseEntity(name = "Deadlift", category = "Strength", instructions = "Hinge at hips with flat back, lift close to shins, lock out hips gently."),
        ExerciseEntity(name = "Lunges", category = "Strength", instructions = "Step forward or back and lower until both knees approach 90 degrees."),
        ExerciseEntity(name = "Pull-ups", category = "Strength", instructions = "Hang from bar, pull chin toward bar using back and arms, lower smoothly."),
        ExerciseEntity(name = "Bent-over Row", category = "Strength", instructions = "Hinge torso slightly forward and pull weight toward lower ribs."),
        ExerciseEntity(name = "Bicep Curls", category = "Strength", instructions = "Keep elbows stationary at sides and curl weights smoothly."),
        ExerciseEntity(name = "Tricep Dips", category = "Strength", instructions = "Lower body by bending elbows behind you, press back up to straight arms."),
        ExerciseEntity(name = "Plank", category = "Strength", instructions = "Hold a straight line from head to heels while engaging core muscles."),
        ExerciseEntity(name = "Lat Pulldown", category = "Strength", instructions = "Pull bar to upper chest while squeezing shoulder blades down and back."),
        ExerciseEntity(name = "Leg Press", category = "Strength", instructions = "Press platform away without locking knees abruptly; control the return."),
        ExerciseEntity(name = "Romanian Deadlift", category = "Strength", instructions = "Keep soft knees and hinge hips back until feeling a hamstring stretch."),

        // Cardio
        ExerciseEntity(name = "Walking", category = "Cardio", instructions = "Brisk, comfortable pace focusing on posture and steady breathing."),
        ExerciseEntity(name = "Running", category = "Cardio", instructions = "Maintain relaxed shoulders, midfoot landing, and conversational or steady effort."),
        ExerciseEntity(name = "Jogging", category = "Cardio", instructions = "Easy aerobic pace suitable for building endurance."),
        ExerciseEntity(name = "Cycling", category = "Cardio", instructions = "Adjust saddle height for slight knee bend at bottom of pedal stroke."),
        ExerciseEntity(name = "Jump Rope", category = "Cardio", instructions = "Light bounces on balls of feet with small wrist rotations."),
        ExerciseEntity(name = "Swimming", category = "Cardio", instructions = "Steady laps with rhythmic breathing."),
        ExerciseEntity(name = "Stair Climbing", category = "Cardio", instructions = "Step evenly using whole foot and keep torso tall."),
        ExerciseEntity(name = "Rowing Machine", category = "Cardio", instructions = "Drive with legs first, then lean slightly and finish with arms."),

        // Flexibility & Mobility
        ExerciseEntity(name = "Yoga Flow", category = "Flexibility", instructions = "Move smoothly between poses while syncing inhales and exhales."),
        ExerciseEntity(name = "Hamstring Stretch", category = "Flexibility", instructions = "Hold gently for 20–30 seconds without bouncing."),
        ExerciseEntity(name = "Hip Flexor Stretch", category = "Flexibility", instructions = "Kneel softly and tuck pelvis forward for a gentle front-hip stretch."),
        ExerciseEntity(name = "Shoulder Mobility", category = "Flexibility", instructions = "Slow arm circles and band pull-aparts to loosen upper back."),
        ExerciseEntity(name = "Static Stretching", category = "Flexibility", instructions = "Cool down with calm holds targeting worked muscle groups."),

        // Sports
        ExerciseEntity(name = "Badminton", category = "Sports", instructions = "Mix footwork rallies and warm up wrists and ankles first."),
        ExerciseEntity(name = "Basketball", category = "Sports", instructions = "Court drills or casual scrimmage."),
        ExerciseEntity(name = "Football / Soccer", category = "Sports", instructions = "Warm up quads and calves before sprinting or kicking."),
        ExerciseEntity(name = "Cricket", category = "Sports", instructions = "Net practice, batting, bowling, or match play."),
        ExerciseEntity(name = "Table Tennis", category = "Sports", instructions = "Quick footwork and rally play.")
    )

    private const val SRC_USDA = "USDA FoodData Central (approx. ref)"
    private const val SRC_IFCT = "IFCT / Indian Food Table (approx. ref)"
    private const val SRC_STD = "Standard Nutrition Table (approx. ref)"

    val starterFoods: List<FoodItemEntity> = listOf(
        // Grains & Carbohydrates
        FoodItemEntity(name = "White Rice (Cooked)", foodGroup = "Carbohydrate", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 130.0, proteinPer100g = 2.7, carbohydratesPer100g = 28.2, fatPer100g = 0.3, dataSource = SRC_USDA),
        FoodItemEntity(name = "Brown Rice (Cooked)", foodGroup = "Carbohydrate", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 123.0, proteinPer100g = 2.7, carbohydratesPer100g = 25.6, fatPer100g = 1.0, dataSource = SRC_USDA),
        FoodItemEntity(name = "Chapati / Roti", foodGroup = "Carbohydrate", servingDescription = "1 medium (40 g)", servingGrams = 40.0, caloriesPer100g = 297.0, proteinPer100g = 9.0, carbohydratesPer100g = 46.0, fatPer100g = 7.5, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Idli", foodGroup = "Carbohydrate", servingDescription = "2 pieces (100 g)", servingGrams = 100.0, caloriesPer100g = 120.0, proteinPer100g = 3.9, carbohydratesPer100g = 24.5, fatPer100g = 0.5, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Dosa (Plain)", foodGroup = "Carbohydrate", servingDescription = "1 medium (100 g)", servingGrams = 100.0, caloriesPer100g = 168.0, proteinPer100g = 3.9, carbohydratesPer100g = 29.0, fatPer100g = 3.7, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Poha (Cooked)", foodGroup = "Carbohydrate", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 130.0, proteinPer100g = 2.5, carbohydratesPer100g = 22.0, fatPer100g = 3.5, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Upma (Cooked)", foodGroup = "Carbohydrate", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 132.0, proteinPer100g = 3.2, carbohydratesPer100g = 20.5, fatPer100g = 4.2, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Oatmeal (Cooked)", foodGroup = "Carbohydrate", servingDescription = "1 bowl (200 g)", servingGrams = 200.0, caloriesPer100g = 71.0, proteinPer100g = 2.5, carbohydratesPer100g = 12.0, fatPer100g = 1.5, dataSource = SRC_USDA),
        FoodItemEntity(name = "Bread (Whole Wheat)", foodGroup = "Carbohydrate", servingDescription = "2 slices (60 g)", servingGrams = 60.0, caloriesPer100g = 247.0, proteinPer100g = 13.0, carbohydratesPer100g = 41.0, fatPer100g = 3.4, dataSource = SRC_USDA),
        FoodItemEntity(name = "Pasta (Cooked)", foodGroup = "Carbohydrate", servingDescription = "1 bowl (160 g)", servingGrams = 160.0, caloriesPer100g = 158.0, proteinPer100g = 5.8, carbohydratesPer100g = 31.0, fatPer100g = 0.9, dataSource = SRC_USDA),
        FoodItemEntity(name = "Sweet Potato (Boiled)", foodGroup = "Carbohydrate", servingDescription = "1 medium (130 g)", servingGrams = 130.0, caloriesPer100g = 76.0, proteinPer100g = 1.4, carbohydratesPer100g = 17.7, fatPer100g = 0.1, dataSource = SRC_USDA),
        FoodItemEntity(name = "Potato (Boiled)", foodGroup = "Carbohydrate", servingDescription = "1 medium (150 g)", servingGrams = 150.0, caloriesPer100g = 87.0, proteinPer100g = 1.9, carbohydratesPer100g = 20.1, fatPer100g = 0.1, dataSource = SRC_USDA),
        FoodItemEntity(name = "Quinoa (Cooked)", foodGroup = "Carbohydrate", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 120.0, proteinPer100g = 4.4, carbohydratesPer100g = 21.3, fatPer100g = 1.9, dataSource = SRC_USDA),

        // Proteins
        FoodItemEntity(name = "Boiled Egg", foodGroup = "Protein", servingDescription = "1 large egg (50 g)", servingGrams = 50.0, caloriesPer100g = 155.0, proteinPer100g = 12.6, carbohydratesPer100g = 1.1, fatPer100g = 10.6, dataSource = SRC_USDA),
        FoodItemEntity(name = "Egg Omelette (Plain)", foodGroup = "Protein", servingDescription = "2 eggs (110 g)", servingGrams = 110.0, caloriesPer100g = 154.0, proteinPer100g = 10.6, carbohydratesPer100g = 0.7, fatPer100g = 11.7, dataSource = SRC_USDA),
        FoodItemEntity(name = "Chicken Breast (Cooked)", foodGroup = "Protein", servingDescription = "1 serving (120 g)", servingGrams = 120.0, caloriesPer100g = 165.0, proteinPer100g = 31.0, carbohydratesPer100g = 0.0, fatPer100g = 3.6, dataSource = SRC_USDA),
        FoodItemEntity(name = "Grilled Fish (Salmon)", foodGroup = "Protein", servingDescription = "1 fillet (120 g)", servingGrams = 120.0, caloriesPer100g = 206.0, proteinPer100g = 22.1, carbohydratesPer100g = 0.0, fatPer100g = 12.4, dataSource = SRC_USDA),
        FoodItemEntity(name = "Tofu (Firm)", foodGroup = "Protein", servingDescription = "1 serving (100 g)", servingGrams = 100.0, caloriesPer100g = 144.0, proteinPer100g = 17.3, carbohydratesPer100g = 2.8, fatPer100g = 8.7, dataSource = SRC_USDA),
        FoodItemEntity(name = "Paneer", foodGroup = "Protein", servingDescription = "1 serving (100 g)", servingGrams = 100.0, caloriesPer100g = 265.0, proteinPer100g = 18.3, carbohydratesPer100g = 3.6, fatPer100g = 20.8, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Dal / Lentil Soup", foodGroup = "Protein", servingDescription = "1 bowl (200 g)", servingGrams = 200.0, caloriesPer100g = 105.0, proteinPer100g = 6.5, carbohydratesPer100g = 15.0, fatPer100g = 2.0, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Chickpeas (Cooked)", foodGroup = "Protein", servingDescription = "1 cup (160 g)", servingGrams = 160.0, caloriesPer100g = 164.0, proteinPer100g = 8.9, carbohydratesPer100g = 27.4, fatPer100g = 2.6, dataSource = SRC_USDA),
        FoodItemEntity(name = "Rajma / Kidney Beans (Cooked)", foodGroup = "Protein", servingDescription = "1 bowl (180 g)", servingGrams = 180.0, caloriesPer100g = 127.0, proteinPer100g = 8.7, carbohydratesPer100g = 22.8, fatPer100g = 0.5, dataSource = SRC_USDA),
        FoodItemEntity(name = "Soy Chunks (Boiled)", foodGroup = "Protein", servingDescription = "1 serving (100 g)", servingGrams = 100.0, caloriesPer100g = 115.0, proteinPer100g = 17.5, carbohydratesPer100g = 11.0, fatPer100g = 0.2, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Whey Protein Powder", foodGroup = "Protein", servingDescription = "1 scoop (30 g)", servingGrams = 30.0, caloriesPer100g = 400.0, proteinPer100g = 78.0, carbohydratesPer100g = 8.0, fatPer100g = 5.0, dataSource = SRC_STD),
        FoodItemEntity(name = "Sprouts (Moong)", foodGroup = "Protein", servingDescription = "1 cup (100 g)", servingGrams = 100.0, caloriesPer100g = 30.0, proteinPer100g = 3.0, carbohydratesPer100g = 5.9, fatPer100g = 0.2, dataSource = SRC_USDA),

        // Dairy
        FoodItemEntity(name = "Milk (Whole)", foodGroup = "Dairy", servingDescription = "1 cup (240 g)", servingGrams = 240.0, caloriesPer100g = 61.0, proteinPer100g = 3.2, carbohydratesPer100g = 4.8, fatPer100g = 3.3, dataSource = SRC_USDA),
        FoodItemEntity(name = "Milk (Low-Fat)", foodGroup = "Dairy", servingDescription = "1 cup (240 g)", servingGrams = 240.0, caloriesPer100g = 42.0, proteinPer100g = 3.4, carbohydratesPer100g = 5.0, fatPer100g = 1.0, dataSource = SRC_USDA),
        FoodItemEntity(name = "Yogurt (Plain)", foodGroup = "Dairy", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 61.0, proteinPer100g = 3.5, carbohydratesPer100g = 4.7, fatPer100g = 3.3, dataSource = SRC_USDA),
        FoodItemEntity(name = "Greek Yogurt (Plain)", foodGroup = "Dairy", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 97.0, proteinPer100g = 9.0, carbohydratesPer100g = 3.6, fatPer100g = 5.0, dataSource = SRC_USDA),
        FoodItemEntity(name = "Cheese (Cheddar)", foodGroup = "Dairy", servingDescription = "1 slice (28 g)", servingGrams = 28.0, caloriesPer100g = 403.0, proteinPer100g = 24.9, carbohydratesPer100g = 1.3, fatPer100g = 33.1, dataSource = SRC_USDA),

        // Vegetables
        FoodItemEntity(name = "Salad (Mixed Greens)", foodGroup = "Vegetable", servingDescription = "1 bowl (120 g)", servingGrams = 120.0, caloriesPer100g = 20.0, proteinPer100g = 1.4, carbohydratesPer100g = 3.6, fatPer100g = 0.2, dataSource = SRC_USDA),
        FoodItemEntity(name = "Broccoli (Steamed)", foodGroup = "Vegetable", servingDescription = "1 cup (100 g)", servingGrams = 100.0, caloriesPer100g = 35.0, proteinPer100g = 2.4, carbohydratesPer100g = 7.2, fatPer100g = 0.4, dataSource = SRC_USDA),
        FoodItemEntity(name = "Spinach (Cooked)", foodGroup = "Vegetable", servingDescription = "1 cup (120 g)", servingGrams = 120.0, caloriesPer100g = 23.0, proteinPer100g = 3.0, carbohydratesPer100g = 3.8, fatPer100g = 0.3, dataSource = SRC_USDA),
        FoodItemEntity(name = "Tomato", foodGroup = "Vegetable", servingDescription = "1 medium (120 g)", servingGrams = 120.0, caloriesPer100g = 18.0, proteinPer100g = 0.9, carbohydratesPer100g = 3.9, fatPer100g = 0.2, dataSource = SRC_USDA),
        FoodItemEntity(name = "Cucumber", foodGroup = "Vegetable", servingDescription = "1 cup sliced (100 g)", servingGrams = 100.0, caloriesPer100g = 15.0, proteinPer100g = 0.7, carbohydratesPer100g = 3.6, fatPer100g = 0.1, dataSource = SRC_USDA),
        FoodItemEntity(name = "Carrot", foodGroup = "Vegetable", servingDescription = "1 medium (60 g)", servingGrams = 60.0, caloriesPer100g = 41.0, proteinPer100g = 0.9, carbohydratesPer100g = 9.6, fatPer100g = 0.2, dataSource = SRC_USDA),
        FoodItemEntity(name = "Mixed Vegetable Sabzi", foodGroup = "Vegetable", servingDescription = "1 bowl (150 g)", servingGrams = 150.0, caloriesPer100g = 95.0, proteinPer100g = 2.8, carbohydratesPer100g = 10.5, fatPer100g = 4.6, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Bell Pepper", foodGroup = "Vegetable", servingDescription = "1 medium (120 g)", servingGrams = 120.0, caloriesPer100g = 31.0, proteinPer100g = 1.0, carbohydratesPer100g = 6.0, fatPer100g = 0.3, dataSource = SRC_USDA),

        // Fruits
        FoodItemEntity(name = "Apple", foodGroup = "Fruit", servingDescription = "1 medium (180 g)", servingGrams = 180.0, caloriesPer100g = 52.0, proteinPer100g = 0.3, carbohydratesPer100g = 13.8, fatPer100g = 0.2, dataSource = SRC_USDA),
        FoodItemEntity(name = "Banana", foodGroup = "Fruit", servingDescription = "1 medium (118 g)", servingGrams = 118.0, caloriesPer100g = 89.0, proteinPer100g = 1.1, carbohydratesPer100g = 22.8, fatPer100g = 0.3, dataSource = SRC_USDA),
        FoodItemEntity(name = "Orange", foodGroup = "Fruit", servingDescription = "1 medium (130 g)", servingGrams = 130.0, caloriesPer100g = 47.0, proteinPer100g = 0.9, carbohydratesPer100g = 11.8, fatPer100g = 0.1, dataSource = SRC_USDA),
        FoodItemEntity(name = "Mango", foodGroup = "Fruit", servingDescription = "1 cup sliced (165 g)", servingGrams = 165.0, caloriesPer100g = 60.0, proteinPer100g = 0.8, carbohydratesPer100g = 15.0, fatPer100g = 0.4, dataSource = SRC_USDA),
        FoodItemEntity(name = "Papaya", foodGroup = "Fruit", servingDescription = "1 cup cubed (145 g)", servingGrams = 145.0, caloriesPer100g = 43.0, proteinPer100g = 0.5, carbohydratesPer100g = 10.8, fatPer100g = 0.3, dataSource = SRC_USDA),
        FoodItemEntity(name = "Strawberries", foodGroup = "Fruit", servingDescription = "1 cup (150 g)", servingGrams = 150.0, caloriesPer100g = 32.0, proteinPer100g = 0.7, carbohydratesPer100g = 7.7, fatPer100g = 0.3, dataSource = SRC_USDA),
        FoodItemEntity(name = "Watermelon", foodGroup = "Fruit", servingDescription = "1 cup diced (150 g)", servingGrams = 150.0, caloriesPer100g = 30.0, proteinPer100g = 0.6, carbohydratesPer100g = 7.6, fatPer100g = 0.2, dataSource = SRC_USDA),

        // Nuts, Seeds & Fats
        FoodItemEntity(name = "Almonds", foodGroup = "Fat", servingDescription = "1 handful (28 g)", servingGrams = 28.0, caloriesPer100g = 579.0, proteinPer100g = 21.2, carbohydratesPer100g = 21.6, fatPer100g = 49.9, dataSource = SRC_USDA),
        FoodItemEntity(name = "Peanuts (Roasted)", foodGroup = "Fat", servingDescription = "1 handful (30 g)", servingGrams = 30.0, caloriesPer100g = 587.0, proteinPer100g = 24.4, carbohydratesPer100g = 21.3, fatPer100g = 49.7, dataSource = SRC_USDA),
        FoodItemEntity(name = "Peanut Butter", foodGroup = "Fat", servingDescription = "1 tbsp (16 g)", servingGrams = 16.0, caloriesPer100g = 588.0, proteinPer100g = 25.1, carbohydratesPer100g = 20.0, fatPer100g = 50.4, dataSource = SRC_USDA),
        FoodItemEntity(name = "Avocado", foodGroup = "Fat", servingDescription = "1/2 medium (100 g)", servingGrams = 100.0, caloriesPer100g = 160.0, proteinPer100g = 2.0, carbohydratesPer100g = 8.5, fatPer100g = 14.7, dataSource = SRC_USDA),
        FoodItemEntity(name = "Olive Oil", foodGroup = "Fat", servingDescription = "1 tbsp (14 g)", servingGrams = 14.0, caloriesPer100g = 884.0, proteinPer100g = 0.0, carbohydratesPer100g = 0.0, fatPer100g = 100.0, dataSource = SRC_USDA),

        // Mixed Dishes / Everyday Items
        FoodItemEntity(name = "Pizza", foodGroup = "Mixed", servingDescription = "1 slice (110 g)", servingGrams = 110.0, caloriesPer100g = 266.0, proteinPer100g = 11.4, carbohydratesPer100g = 33.3, fatPer100g = 9.7, dataSource = SRC_USDA),
        FoodItemEntity(name = "Vegetable Biryani", foodGroup = "Mixed", servingDescription = "1 plate (250 g)", servingGrams = 250.0, caloriesPer100g = 152.0, proteinPer100g = 3.5, carbohydratesPer100g = 24.5, fatPer100g = 4.5, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Chicken Biryani", foodGroup = "Mixed", servingDescription = "1 plate (250 g)", servingGrams = 250.0, caloriesPer100g = 185.0, proteinPer100g = 9.5, carbohydratesPer100g = 22.0, fatPer100g = 6.2, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Sambar", foodGroup = "Vegetable", servingDescription = "1 bowl (200 g)", servingGrams = 200.0, caloriesPer100g = 65.0, proteinPer100g = 2.8, carbohydratesPer100g = 9.5, fatPer100g = 1.8, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Chole (Chickpea Curry)", foodGroup = "Protein", servingDescription = "1 bowl (200 g)", servingGrams = 200.0, caloriesPer100g = 148.0, proteinPer100g = 6.2, carbohydratesPer100g = 19.5, fatPer100g = 5.0, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Khichdi", foodGroup = "Mixed", servingDescription = "1 bowl (200 g)", servingGrams = 200.0, caloriesPer100g = 120.0, proteinPer100g = 4.2, carbohydratesPer100g = 20.0, fatPer100g = 2.5, dataSource = SRC_IFCT),
        FoodItemEntity(name = "Vegetable Sandwich", foodGroup = "Mixed", servingDescription = "1 sandwich (130 g)", servingGrams = 130.0, caloriesPer100g = 198.0, proteinPer100g = 6.5, carbohydratesPer100g = 28.0, fatPer100g = 6.5, dataSource = SRC_STD),
        FoodItemEntity(name = "Tea with Milk (Unsweetened)", foodGroup = "Other", servingDescription = "1 cup (180 g)", servingGrams = 180.0, caloriesPer100g = 28.0, proteinPer100g = 1.5, carbohydratesPer100g = 2.4, fatPer100g = 1.4, dataSource = SRC_STD),
        FoodItemEntity(name = "Black Coffee", foodGroup = "Other", servingDescription = "1 cup (240 g)", servingGrams = 240.0, caloriesPer100g = 2.0, proteinPer100g = 0.1, carbohydratesPer100g = 0.0, fatPer100g = 0.0, dataSource = SRC_USDA),
        // Example item demonstrating honest missing-data handling
        FoodItemEntity(name = "Homemade Dish (Unknown Recipe)", foodGroup = "Other", servingDescription = "1 bowl (200 g)", servingGrams = 200.0, caloriesPer100g = null, proteinPer100g = null, carbohydratesPer100g = null, fatPer100g = null, dataSource = "Unverified / User entry needed")
    )
}
