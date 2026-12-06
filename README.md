# Canopy

Canopy is a Java desktop planner for students who use Canvas. It brings course deadlines and personal tasks into one place so students can see what is due, plan their week, and keep track of what they have finished.

Built for CSC207 at the University of Toronto.

## What you can do

| Feature | What it does |
| --- | --- |
| **Home and task lists** | See upcoming deadlines and course progress. Search by task or course, filter by status, and sort by due date, weight, name, or priority. |
| **This Week** | Browse deadlines on a Monday–Sunday calendar and see how many tasks due this week are done. Click a task to see its details. |
| **Manage Courses** | Move several courses at once between Active, Miscellaneous, and Archived. Canopy uses Canvas term dates to suggest a group and saves your manual choices. |
| **Personal tasks and due dates** | Add your own tasks, set a personal due date for a Canvas assignment, and move a finished assignment back to To Do. |
| **Course Summary** | View course progress and Canvas assignment-group weights. |
| **Focus timer and Notepad** | Run a Pomodoro timer for a task, or write, search, and export notes as PDFs. |
| **AI Study Assistant** | Generate a suggested study plan for an assignment and save selected steps as personal tasks. This feature requires an OpenRouter API key. |

## Getting started

You’ll need **JDK 26**, **IntelliJ IDEA**, and a Canvas API access token authorized for local testing.

1. Clone the repository.

   ```sh
   git clone https://github.com/enniazhao/Canopy.git
   cd Canopy
   ```

2. Open the `Canopy` folder in IntelliJ and load it as a Maven project. Under **File → Project Structure → Project**, set the Project SDK to **JDK 26**.
3. Open [`Main.java`](src/main/java/csc207/g2/Main.java). Click the green run arrow beside `main` and choose **Run 'Main.main()'**. Use the project folder as the run configuration’s working directory.
4. Enter your Canvas URL and API access token in Canopy, then click **Log in**. For U of T Quercus, use `https://q.utoronto.ca`.
5. Click the **Sync courses** icon near the bottom of the sidebar to refresh your course data. Open **This Week** to browse deadlines or click **Add Task** to create a personal task.

## Optional AI setup

In **Settings → AI Study Assistant (OpenRouter)**, choose a model, enter your OpenRouter API key, and click **Save AI Settings**. Then open a Canvas assignment and click **AI Break Down** to generate a study plan.

This feature sends assignment information, including the title and description, to OpenRouter. Review the suggestions before adding them to your task list.

## Local data

Canopy stores settings, personal tasks, course groups, notes, and cached Canvas data in JSON files in the app’s working directory. Keep your API keys and local data private. Changes to task completion and personal due dates apply within Canopy.

## Run the tests

If Maven is available in your terminal, run this from the repository root:

```sh
mvn test
```

In IntelliJ, you can also use **Maven → Canopy → Lifecycle → test**. The Maven build runs Checkstyle and the JUnit 5 tests. Run the full suite with a graphical desktop available because some tests open Swing dialogs.

## Project structure

- [`entities`](src/main/java/csc207/g2/entities) contains the core models for courses, assignments, and personal tasks.
- [`usecase`](src/main/java/csc207/g2/usecase) contains application logic and input, output, and data-access interfaces.
- [`adapters`](src/main/java/csc207/g2/adapters) connects the use cases to the user interface through controllers, presenters, and view models.
- [`framework`](src/main/java/csc207/g2/framework) contains the Swing and FlatLaf interface, Canvas and OpenRouter clients, and local storage.
- [`AppBuilder.java`](src/main/java/csc207/g2/app/AppBuilder.java) wires these parts together. [`src/test/java`](src/test/java) contains the tests.
