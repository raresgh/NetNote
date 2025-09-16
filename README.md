# CSEP Template Project

This repository contains the template for the CSE project. Please extend this README.md with sufficient instructions that will illustrate for your TA and the course staff how they can run your project.

To run the template project from the command line, you either need to have [Maven](https://maven.apache.org/install.html) installed on your local system (`mvn`) or you need to use the Maven wrapper (`mvnw`). You can then execute

	mvn clean install

to package and install the artifacts for the three subprojects. Afterwards, you can run ...

	cd server
	mvn spring-boot:run

to start the server or ...

	cd client
	mvn javafx:run

to run the client. Please note that the server needs to be running, before you can start the client.

Once this is working, you can try importing the project into your favorite IDE.

# Keyboard Shortcuts

### General Navigation
- **Ctrl + Tab**: Escapes from the Markdown text area and sets focus on the side menu.
- **Esc**: Sets focus on the search bar and closes the "Edit Collections" page or "Create Note" page.

### Creating Notes
- **Ctrl + N + ENTER**: Opens the "Create Note" menu.

---

### Steps for Creating a Note
1. **Ctrl + Tab**: Escape from the text area in the "Create Note" page and move to the list view.
2. **Arrow Up/Down**: Navigate to select your desired collection, then press **Enter** to highlight it.
3. **Tab**: Move to the radio button, then press **Enter** to confirm your selection.
4. **Ctrl + Tab**: Moves to the "Save" button directly and press **Enter** to create your note.

---