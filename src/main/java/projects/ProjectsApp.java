package projects;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

import projects.entity.Project;
import projects.exception.DbException;
import projects.service.ProjectService;

public class ProjectsApp {
	
	private Scanner scanner = new Scanner(System.in);
	private ProjectService projectService = new ProjectService();
	private Project curProject;

	// @formatter:off
	private List<String> operations = List.of( // Establishing the menu to apply CRUD operations on our projects
	    "1) Add a project",
	    "2) List projects",
	    "3) Select a project",
	    "4) Update project details",
	    "5) Delete a project"
	);
	// @formatter:on

	
	public static void main(String[] args) {
		new ProjectsApp().processUserSelections(); // This is how we process user input
	}
	
	private void processUserSelections() {
		boolean done = false; // As long as this is false, continue operating the program
		    
		while(!done) {
			try {
				int selection = getUserSelection();

				switch(selection) {
					case -1: // If no input is given, set done to true, thus ending the program loop
						done = true;
						break;

					case 1:
						createProject();
						break;
						
					case 2:
						listProjects();
						break;
						
					case 3:
						selectProject();
						break;
						
					case 4:
						updateProjectDetails();
						break;
						
					case 5:
						deleteProject();
						break;

					default:
						System.out.println("\n" + selection + " is not a valid selection. Try again."); // Any valid number returns an error.
						break;
					}
				}
				
				catch(Exception e) {
					System.out.println("\nError: " + e + " Try again."); // And if you enter something truly wacky, you get an exception. 
				}
			}
	  	}
		
	private void deleteProject() { // Our delete a project method
		listProjects(); // Show a list of available projects to delete
		Integer projectId = getIntInput("Enter a project ID to select a project"); // Prompt the user to give a selection
		projectService.deleteProject(projectId); // Pass it off to the service, which will pass to the DAO, and back again
		
		System.out.println(projectId + " has been deleted.");
	}

	private void updateProjectDetails() { // Our project update method
		if (Objects.isNull(curProject)) { // The user has no selected project
			System.out.println("\nPlease select a project."); // So tell them to pick one.
			return;
		}
		
		String projectName = getStringInput("Enter the project name[" + curProject.getProjectName() + "]"); // Establish all our project variables
		BigDecimal estimatedHours = getDecimalInput("Enter the estimated hours[" + curProject.getEstimatedHours() + "]");
		BigDecimal actualHours = getDecimalInput("Enter the actual hours[" + curProject.getActualHours() + "]");
		Integer difficulty = getIntInput("Enter the project difficulty (1-5)[" + curProject.getDifficulty() + "]");
		String notes = getStringInput("Enter the project notes[" + curProject.getNotes() + "]");
		
		Project project = new Project(); // Create a new project object
		project.setProjectName(Objects.isNull(projectName) ? curProject.getProjectName() : projectName); // Prepare our variables
		project.setEstimatedHours(Objects.isNull(estimatedHours) ? curProject.getEstimatedHours() : estimatedHours);
		project.setActualHours(Objects.isNull(actualHours) ? curProject.getActualHours() : actualHours);
		project.setDifficulty(Objects.isNull(difficulty) ? curProject.getDifficulty() : difficulty);
		project.setNotes(Objects.isNull(notes) ? curProject.getNotes() : notes);
		project.setProjectId(curProject.getProjectId());
		
		projectService.modifyProjectDetails(project); // Pass it off to the service, which will pass to the DAO, and back again
		curProject = projectService.fetchProjectById(curProject.getProjectId()); // Make sure we are working with the correct project after it updates
		
	}

	private void selectProject() { // Our select project method
		listProjects(); // Show what projects we have
		Integer projectId = getIntInput("Enter a project ID to select a project"); // Get input
		
		curProject = null; // Set up our curProject variable
		
		curProject = projectService.fetchProjectById(projectId); // Put the project ID into the curProject variable. Simple!
		
	}

	private void listProjects() { // Our list project method
		List<Project> projects = projectService.fetchAllProjects(); // Create a new list object, pass it off to the service, then the dao, then back
		
		System.out.println("\nProjects: "); // Here's our projects
		
		for(Project project : projects) { // For every project in projects, print it on its own line
			System.out.println("	"
					+ project.getProjectId()
					+ ": "
					+ project.getProjectName());
		}
		
	}

	private int getUserSelection() { // This is how we get user input.
		printOperations(); // Print our list of operations

		Integer input = getIntInput("Enter a menu selection"); // Prompt for input

		if (Objects.isNull(input)) { // If the user enters nothing, set to negative 1 (exit the loop)
			return -1;
		} else { // Otherwise, return the input
			return input;
		}
	}
	
	private void printOperations() { // This is how we print the available menu options from the list we made.
		System.out.println("\nThese are the available selections. Press the Enter key to quit:");
		
		for(String line : operations) { // For every line in our string list, print it
			System.out.println("	" + line);
		}
		
		if (Objects.isNull(curProject)) { // Make sure they know if a project is selected or not.
			System.out.println("\nYou are not working with a project.");
		} else {
			System.out.println("\nYou are working with project: " + curProject);
		}
	}
	
	private Integer getIntInput(String prompt) { // Here's how we process user number input
		String input = getStringInput(prompt); // Call our string input method to print setup text and get the input

		if(Objects.isNull(input)) { // If no data is input...
			return null; // Return nothing
			}

		try {
			return Integer.valueOf(input); // Check to make sure they actually input a number
			}
		catch(NumberFormatException e) {
			throw new DbException(input + " is not a valid number."); // If they didn't, complain about it
			}
		}
	
	private BigDecimal getDecimalInput(String prompt) { // Here's how we process user decimal input
		String input = getStringInput(prompt); // Call our string input method to print setup text and get the input

		if(Objects.isNull(input)) { // If no data is input...
			return null; // Return nothing
			}

		try {
			return new BigDecimal(input).setScale(2); // Check to make sure they actually input a number, and crop the decimal to two positions (e.g. 4.56)
			}
		catch(NumberFormatException e) {
			throw new DbException(input + " is not a valid decimal number."); // Complain if it's not a valid number
			}
		}
	
	private String getStringInput(String prompt) { // Here's how we process user text input
		System.out.print(prompt + ": "); // This is the actual bit that prints the setup text
		String input = scanner.nextLine(); // Initiate the scanner for our input
		
		if (input.isBlank()) { // If they don't input anything...
			return null; // Return nothing
			} else {
			return input.trim(); // Trim out white space to keep things clean so the other parts of the code can read what's happening
			}
	}

	  
	private void createProject() { // Our create project method
		String projectName = getStringInput("Enter the project name"); // Get a variety of input methods (see above) to set name, estimated hours, etc.
		BigDecimal estimatedHours = getDecimalInput("Enter the estimated hours");
		BigDecimal actualHours = getDecimalInput("Enter the actual hours");
		Integer difficulty = getIntInput("Enter the project difficulty (1-5)");
		String notes = getStringInput("Enter the project notes");

		Project project = new Project(); // Create a new project object

		project.setProjectName(projectName); // Take the variables we just created and put them into the project object
		project.setEstimatedHours(estimatedHours);
		project.setActualHours(actualHours);
		project.setDifficulty(difficulty);
		project.setNotes(notes);

		Project dbProject = projectService.addProject(project); // Pass it to the service, then the DAO, then back
		System.out.println("You have successfully created project: " + dbProject); // Upon successfully creating a project, print it out
		}
		
		
}
