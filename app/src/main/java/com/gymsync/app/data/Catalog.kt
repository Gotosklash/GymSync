package com.gymsync.app.data

object Catalog {
    val exercises = listOf(
        Exercise("bench-press", "Bench press", Muscle.Chest, 40.0, "Keep your shoulder blades back and lower the bar to the middle of your chest."),
        Exercise("incline-press", "Incline dumbbell press", Muscle.Chest, 14.0, "Set the bench to about 30 degrees and press up and slightly in."),
        Exercise("chest-fly", "Cable fly", Muscle.Chest, 10.0, "Keep a small bend in your elbows and bring your hands together in a wide arc."),
        Exercise("push-up", "Push-up", Muscle.Chest, 0.0, "Keep a straight line from your head to your heels.", bodyweight = true),
        Exercise("pull-up", "Pull-up", Muscle.Back, 0.0, "Start from a full hang and pull your elbows down to your sides.", bodyweight = true),
        Exercise("barbell-row", "Barbell row", Muscle.Back, 40.0, "Hinge at the hips, keep your back flat and pull the bar to your stomach."),
        Exercise("lat-pulldown", "Lat pulldown", Muscle.Back, 40.0, "Lean back a little and pull the bar to the top of your chest."),
        Exercise("deadlift", "Deadlift", Muscle.Back, 60.0, "Keep the bar close to your legs and push the floor away."),
        Exercise("overhead-press", "Overhead press", Muscle.Shoulders, 25.0, "Squeeze your glutes and press the bar straight up over your head."),
        Exercise("lateral-raise", "Lateral raise", Muscle.Shoulders, 7.0, "Lift out to the side until your arms are level with your shoulders."),
        Exercise("face-pull", "Face pull", Muscle.Shoulders, 15.0, "Pull the rope to your forehead and spread your hands apart."),
        Exercise("biceps-curl", "Biceps curl", Muscle.Biceps, 10.0, "Keep your elbows by your sides and lower the weight slowly."),
        Exercise("hammer-curl", "Hammer curl", Muscle.Biceps, 10.0, "Curl with your palms facing each other."),
        Exercise("triceps-pushdown", "Triceps pushdown", Muscle.Triceps, 20.0, "Keep your elbows still and straighten your arms all the way."),
        Exercise("dips", "Dips", Muscle.Triceps, 0.0, "Lower until your elbows reach about 90 degrees.", bodyweight = true),
        Exercise("squat", "Squat", Muscle.Legs, 50.0, "Sit down between your hips and keep your whole foot on the floor."),
        Exercise("leg-press", "Leg press", Muscle.Legs, 90.0, "Lower the weight until your knees reach about 90 degrees."),
        Exercise("romanian-deadlift", "Romanian deadlift", Muscle.Legs, 50.0, "Push your hips back until you feel a stretch behind your legs."),
        Exercise("calf-raise", "Calf raise", Muscle.Legs, 40.0, "Pause for a second at the top."),
        Exercise("leg-raise", "Hanging leg raise", Muscle.Abs, 0.0, "Lift your legs without swinging.", bodyweight = true),
        Exercise("cable-crunch", "Cable crunch", Muscle.Abs, 25.0, "Curl your ribs down to your hips."),
        Exercise("wrist-curl", "Wrist curl", Muscle.Forearms, 8.0, "Rest your forearms on a bench and curl only your wrists."),
        Exercise("farmers-walk", "Farmer's walk", Muscle.Forearms, 20.0, "Stand tall and count each step as a rep."),
    )

    val plans = listOf(
        Plan("push", "Push day", "Chest, shoulders and triceps", 45,
            listOf("bench-press", "incline-press", "overhead-press", "lateral-raise", "triceps-pushdown", "dips")),
        Plan("pull", "Pull day", "Back, biceps and forearms", 45,
            listOf("deadlift", "lat-pulldown", "barbell-row", "face-pull", "biceps-curl", "wrist-curl")),
        Plan("legs", "Leg day", "Legs and abs", 40,
            listOf("squat", "romanian-deadlift", "leg-press", "calf-raise", "leg-raise")),
        Plan("full", "Full body", "A bit of everything", 35,
            listOf("squat", "bench-press", "barbell-row", "overhead-press", "cable-crunch")),
    )
}
