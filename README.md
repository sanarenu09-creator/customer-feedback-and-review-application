## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).

## Admin Panel

This project includes a simple admin panel with hard-coded credentials to view all rows in the `customers` table.

- Username: `admin`
- Password: `admin123`

How to run:

1. Compile the project (from workspace root):

	javac -d bin -sourcepath src src\*.java src\customerfeedback\*.java

2. Run the app (include the MySQL connector JAR on the classpath):

	# Windows PowerShell
	java -cp "bin;lib\mysql-connector-j-9.4.0.jar" customerfeedback

	# If you use a different connector version, replace the JAR filename above accordingly.

Open the "Admin" button in the left navigation. Enter the credentials above to view and refresh all customer feedback rows.
