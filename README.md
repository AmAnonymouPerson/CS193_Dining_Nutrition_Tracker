# CS193_Dining_Nutrition_Tracker

A Java based command-line application that helps people at Purdue look at dining hall menus, filter foods based on dietary restrictions and allergies, plan out meals, calculate nutritional totals of their meals, and compare those totals against personal, set nutrition targets.

## The Problem

I wanted to be more conscious of whether I was being healthy with my meals, but couldn't easily track that macro nutrients I got every day. The Purdue Dining API could give that information but tracking it manually was very tedious. 

This project aims to simplify that process for people like myself. It allows users to explore dining menus based on their dietary needs and preferences, put together a planned meal, and see its combined nutrient content without having to perform those calculations themselves.

## Features

- Select a Purdue dining hall, date, and available meal session, with scheduled meal hours displayed when available.
- Retrieve menus and individual food nutrition data from the Purdue Dining API.
- Filter menus using published allergen, vegetarian, and vegan information.
- Warn users about known dietary conflicts or incomplete allergen information before adding affected foods.
- Add and remove foods from a planned meal and adjust serving quantities, including fractional servings.
- Calculate totals for 12 nutrients, including calories, protein, carbohydrates, fat, fiber, sodium, calcium, and iron.
- Identify missing individual nutrient values and items with no nutritional information at all.
- Handle invalid input and failed network requests with appropriate messages.
- Set, update, remove, and view personal meal targets for calories, protein, carbohydrates, and fat; compare current totals against those targets.

## How It Works

1. **Menu retrieval:** The user selects a dining hall and date. The application sends an HTTP request to the Purdue Dining API and uses Gson to deserialize the JSON response into a hierarchy of `Location`, `Meal`, `Station`, and `Item` objects. The user then selects an available meal session.
2. **Command loop:** After displaying the selected menu, the application accepts commands to inspect foods, manage dietary restrictions, build a planned meal, calculate nutritional totals, and manage or compare nutritional goals.
3. **Item retrieval and caching:** Detailed nutritional information is requested by item ID only when the user views or adds a food item. Successfully retrieved details are stored in the existing `Item` object and reused during the session.
4. **Dietary filtering:** Known dietary conflicts are excluded when displaying the filtered menu. Foods with incomplete allergen information remain visible with warnings. Attempting to add a food item with a known conflict or unknown compatibility requires user confirmation.
5. **Meal management:** `ItemEntry` objects associate selected food items with user-entered serving quantities. `ItemList` maintains the planned meal independently of the dining hall menu.
6. **Nutritional aggregation:** When the user requests totals or compares goals, `ItemList` resets the aggregate values and recalculates them from the current meal entries. Each available nutrient value is multiplied by the corresponding serving quantity. Missing individual nutrients and entirely missing nutrition records are tracked and reported separately.
7. **Nutritional goals:** Four `NutritionGoal` objects store optional meal targets for calories (kcal), protein, total carbohydrate, and total fat (g). The `compare` command recalculates the current meal using the existing aggregation logic, matches each configured goal to its corresponding nutrient by name, and displays the target, known total, percentage of target, and missing-data warnings.

### System Diagram

![System flowchart showing menu retrieval, the command loop, dietary filtering, item retrieval, meal management, nutritional aggregation, and goal management and comparison](docs/System-diagram.png)

### Design Decisions

**Lazy loading and caching:** I was really happy with the way I handled retrieving item nutritional data. I was initially planing on API requests for every item in the menu but I found a way to only do so when the user needed that information while also avoiding redundant API requests. 

**A predefined list of aggregate nutrients:** I ended up hard-coding certain pieces of data after much deliberation. One example was the aggregate nutrient array for the calculations. I initially had a dynamically growing aggregate nutrient array based on what was there in the item's nutrition array, but realizing that the naming was consistent across all the examples I looked at, I realized that hard-coding the initial aggregate nutrient array would make the code logic much simpler while still functioning the same. Its a tradeoff that I deemed worth the simplification.

**Separating responsibilities:** `Item` represents food data from the API, while `ItemEntry` represents a food item selected by the user with its own serving quantity. Similarly, `AggregateNutrient` extends `Nutrient` with the additional state needed to track totals and incomplete information. These distinctions help keep the original item data separate from user-specific calculations. The post-MVP `NutritionGoal` class also keeps user-defined targets separate from the calculated totals and reuses the existing aggregation logic rather than maintaining a second set of totals.

## Tech Stack

- **Language:** Java 23
- **Build and dependency management:** Apache Maven
- **HTTP requests:** Java `HttpClient`
- **JSON deserialization:** Gson 2.15.0
- **Terminal input:** Java `Scanner`
- **Date handling:** Java `LocalDate`
- **Data source:** [Purdue Dining API (v2)](https://api.hfs.purdue.edu/menus/v2)
- **Data storage:** Java objects and collections held in memory for the current session
- **Development environment:** IntelliJ IDEA

## Project Structure

```text
CS193_Dining_Nutrition_Tracker/
├── docs/                # Planning documents and system diagram
├── src/
│   └── main/
│       └── java/        # Java source files
├── .gitignore
├── pom.xml              # Maven build configuration and dependencies
└── README.md
```

Key classes:

| Class | Responsibility |
| --- | --- |
| `Main` | Application entry point, user input, initial API request, and command handling |
| `Location`, `Meal`, `Station`, `Hours` | Dining menu structure, meal availability, and menu display |
| `Item` | Food data, on-demand nutrition retrieval, caching, and dietary validation |
| `Nutrient`, `Allergen` | Individual nutrition and dietary information from the API |
| `ItemEntry` | A selected food and its serving quantity |
| `ItemList` | Planned meal management, nutritional calculations, and reporting |
| `AggregateNutrient` | Nutrient totals and tracking of incomplete values |
| `NutritionGoal` | Optional user-defined target and comparison with the matching aggregate nutrient |

## Setup and Installation

### Prerequisites

- Java Development Kit (JDK) 23
- Apache Maven (a recent 3.9.x version is recommended)
- Git
- An internet connection to download dependencies and access the Dining API

Check that Java and Maven are available from your terminal:

```bash
java -version
mvn -version
```

Maven should also report that it is using Java 23.

### Clone and run from the terminal

1. Clone the repository and enter its root directory:

   ```bash
   git clone https://github.com/AmAnonymouPerson/CS193_Dining_Nutrition_Tracker.git
   cd CS193_Dining_Nutrition_Tracker
   ```

2. Compile the application and download its dependencies:

   ```bash
   mvn compile
   ```

3. Run the application's `Main` class using the Maven Exec Plugin:

   ```bash
   mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=Main"
   ```

   The plugin can be invoked directly without adding it to `pom.xml`.

### Alternatively, run in IntelliJ IDEA

1. Open the cloned repository as a project in IntelliJ IDEA.
2. Set the project SDK to JDK 23 and import the Maven configuration from `pom.xml`.
3. Open `src/main/java/Main.java`.
4. Run the `main()` method using the Run button.

## Usage

When the application starts, select a dining hall, enter a date in `yyyy-MM-dd` format, and select an available meal session. The program then displays the menu, organized by station. Each food is identified by a station letter and item number (for example, `a2`). The program also gives these instructions to the user already.

| Command | Description |
| --- | --- |
| `options` | Show available commands. |
| `print` | Display the menu with current dietary filters. |
| `view` | Select an item and display its nutritional information. |
| `add` | Add an item to the planned meal and specify servings when available. |
| `remove` | Remove an item from the planned meal. |
| `servings` | Change the serving quantity of an existing meal entry. |
| `meal` | Display the current planned meal. |
| `nutrition` | Calculate and display nutritional totals and missing-data warnings. |
| `add allergen` | Add an allergen or dietary restriction to the active filters. |
| `remove allergen` | Remove an active dietary restriction. |
| `allergens` | Display active dietary restrictions. |
| `set goal` | Select one of four supported nutrients and set or replace a positive, finite target. |
| `remove goal` | Clear the selected nutrient target. |
| `goals` | List current targets, including unset goals. |
| `compare` | Recalculate meal totals and display comparisons for set targets, with missing-data warnings. |
| `exit` | Close the application. |

Serving quantities are multiples of the serving size reported by the API. For example, if a food item has a serving size of `1/2 Cup`, entering `2` represents one cup and entering `0.5` represents a quarter cup.

### Example Usage

The following example is based on a manual test using Ford's dinner menu on November 29, 2026. Menu contents, item identifiers, and nutrition values may vary for different days.

After selecting the meal session, the following inputs add a serving of Jasmine Rice and an entry for the Salad Bar, which had no nutritional information during testing and API response inspection:

```text
add
c3
1
add
h1
nutrition
```

The resulting nutrition output was:

```text
Calories: 102.06 (kcal)
Total fat: 0.00 (g)
Saturated fat: 0.00 (g)
Cholesterol: 0.00 (mg)
Sodium: 0.00 (mg)
Total Carbohydrate: 22.68 (g)
Sugar: 0.00 (g)
Added Sugar: 0.00 (g)
Dietary Fiber: 0.56 (g)
Protein: 2.27 (g)
Calcium: 5.67 (mg)
Iron: 0.23 (mg)
These items had no nutritional information at all: 2
```

The calculated values represent the available nutrition data, not necessarily the entire meal. The warning identifies the second entry as missing from the calculations.

### Nutrition Goals Example (Post-MVP)

In a separate manual test, with a fresh meal from the same menu, the following commands set calorie and protein targets and compare them against one serving of Jasmine Rice without first running `nutrition`:

```text
set goal
1
200
set goal
2
5
add
c3
1
compare
```

The comparison output was:

```text
Calories: 200.00 kcal
Meal total amount: 102.06 kcal
Percentage of target: 51.03% (Below target)
Protein: 5.00 g
Meal total amount: 2.27 g
Percentage of target: 45.36% (Below target)
```

Use `servings` to adjust a meal entry and `compare` again to see updated results. Targets are numerical meal references, not recommended daily intakes or upper/lower limits. When missing-data warnings appear, the displayed percentages are based only on known values.

## Testing

The MVP was manually tested against actual Purdue dining menus. Tests covered:

- Single-item and multi-item nutrient calculations, fractional servings, duplicate items, serving changes, and item removal.
- Empty meals, items without nutritional information, and recalculation after changes to the meal.
- Dietary filtering, adding and removing restrictions, warnings, and confirmation or cancellation of food additions.
- Invalid serving inputs, including zero, negative values, `NaN`, infinity, and non-numeric input.
- Initial network failure by disconnecting from the internet and confirming that the application exits with an error message rather than a stack trace.
- Regression testing of nutrition retrieval and aggregation after refactoring the missing-data checks.

The nutrition-goals feature was implemented on `feature/nutrition-goals`, manually tested, and merged into `main`. Testing covered:

- Initially unset goals, multiple targets, invalid nutrient indices and invalid target values.
- Empty-meal comparisons, recalculation without first running `nutrition`, serving changes, and percentages above 100%.
- Replacement and removal of targets, and warnings for items with no nutrition information.
- Regression checks of all 12 meal totals, removal of missing-data entries, and allergen filtering and cancellation.

Automated tests for synthetic malformed or partially missing API responses remain an opportunity for future improvement. Missing individual nutrient values in goal comparisons have not been separately runtime-tested.

## Limitations

- The application depends on the availability and accuracy of Purdue's dining data. New menu and item requests require an internet connection.
- Nutrition totals use available nutrient values only. Missing data is flagged and not estimated. A displayed zero is not proof that an incompletely documented meal contains none of that nutrient.
- Allergen and dietary filters are based on published information and cannot guarantee that a food is safe for someone with an allergy, including risks of cross-contact. Users with allergies should verify information with dining staff, especially for items that don't have that information available through the Dining API.
- A default quantity of one is used when the API does not provide a serving size, so the actual portion represented may be uncertain.
- The current application is terminal-based. Planned meals, restrictions, nutritional goals, and cached item data are held in memory and are not saved between sessions.
- Only the 12 predefined aggregate nutrients are included in meal totals.
- Goal comparisons support four nutrients and positive finite targets. They report percentages of known totals and warn about missing data; they do not recommend target values or distinguish minimum from maximum goals. When nutrition is incomplete, a below-target status may change if missing values become available.

## Roadmap

### Completed MVP

- [x] Dining hall, date, and meal session selection
- [x] Live menu and on-demand nutrition retrieval
- [x] Item-detail caching
- [x] Allergen, vegetarian, and vegan filtering with warnings
- [x] Planned meal creation and item removal
- [x] Adjustable serving quantities
- [x] Nutritional aggregation and incomplete-data reporting
- [x] Input validation and network error handling

### Originally planned post-MVP features

- [x] Support fractional serving quantities (completed during MVP development).
- [x] Compare meal totals against user-entered nutritional goals (completed after the MVP on `feature/nutrition-goals`, tested and merged into `main`).
- [ ] Recommend meals based on nutritional goals and food preferences.

### Longer-term improvements

- [ ] Build a more intuitive graphical interface for meal planning and dietary filtering.
- [ ] Add persistent meal history to support tracking nutrient intake over time instead of just one session.
- [ ] Expand automated testing of incomplete API responses.

The long term goal is to make the existing meal-planning functionality accessible through a more intuitive, user friendly interface that anyone can use without much friction. Eventually, I think adding suggestions for meals based on the users goals would also be a helpful feature to provide. The current system is also session specific so making it so that information is tracked over time could also be really helpful for tracking progress.

## Design Documents

- [Eisenhower Matrix](docs/eisenhower-matrix.pdf)
- [System Diagram (PNG)](docs/System-diagram.png)
- [Editable System Diagram (draw.io)](docs/System-diagram.drawio)

## What I Learned

One of the challenges I did not initially predict was keeping track of the code as more code kept piling up. At times, I'd look at certain sections, question why I did something a certain way, and then change the implementation only to discover that it broke something down the line. This project ended up showing me why maintaining readable code, preferring familiar coding logic, and using comments is so vital in professional environments because even when it was just myself, I kept losing track of what I was looking. 
## Demo
This link goes to a google drive with the [video walkthrough (4:00)](https://drive.google.com/drive/folders/1cfn6XOoPH3X2wiV0knCrdnKT9eRI8MeF?usp=sharing) 

## Author

Aryan Komati
