package projects.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import projects.entity.Category;
import projects.entity.Material;
import projects.entity.Project;
import projects.entity.Step;
import projects.exception.DbException;
import provided.util.DaoBase;

public class ProjectDao extends DaoBase {
	
	private static final String CATEGORY_TABLE = "category"; //These only exist for this class, nowhere else, and they are immutable
	private static final String MATERIAL_TABLE = "material";
	private static final String PROJECT_TABLE = "project";
	private static final String PROJECT_CATEGORY_TABLE = "project_category";
	private static final String STEP_TABLE = "step";
	
	public Optional<Project> fetchProjectById(Integer projectId) {
		String sql = "SELECT * FROM " + PROJECT_TABLE + " WHERE project_id = ?"; // Query
		
		try(Connection conn = DbConnection.getConnection()) { // Starting the connection
			startTransaction(conn); // Access the db
			
			try {
				Project project = null; // Create a null project to store data inside of
				
				try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Getting our prepared statement ready
					setParameter(stmt, 1, projectId, Integer.class); // Replace the question mark with the project ID number
					
					try(ResultSet rs = stmt.executeQuery()) { // Apply the query to the db
						if(rs.next()) {
							project = extract(rs, Project.class); // Extract data from that query and replace our null
						}
					}
				}
				
		        if(Objects.nonNull(project)) {
		            project.getMaterials().addAll(fetchMaterialsForProject(conn, projectId));
		            project.getSteps().addAll(fetchStepsForProject(conn, projectId));
		            project.getCategories().addAll(fetchCategoriesForProject(conn, projectId));
		          }
				
				commitTransaction(conn);
				
				return Optional.ofNullable(project); // this might be null.
				
			}
			catch(Exception e) { // Something went wrong
				System.out.print("Oops! ");
				rollbackTransaction(conn); // Undo the changes we made
				throw new DbException(e);
			}
		}
		
		catch(SQLException e) { // Connection error, possibly
			throw new DbException(e);
		}
	}
	
	public Project insertProject(Project project) { //We're calling the project class and the method insert project, which is a project object named project
		
		// @formatter:off
		String sql = "" // We're generating our SQL query
				+ "INSERT INTO " + PROJECT_TABLE + " "
				+ "(project_name, estimated_hours, actual_hours, difficulty, notes) " // The five columns (rows? I forget) we're going to insert into
				+ "VALUES "
				+ "(?, ?, ?, ?, ?)"; // The data we are going to insert. Question marks will be filled in later.
		// @formatter:on
		
		try(Connection conn = DbConnection.getConnection()) { // Starting the connection
			startTransaction(conn); // Trying to access the db
			
			try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Getting our prepared statement ready so we can replace the question marks
				setParameter(stmt, 1, project.getProjectName(), String.class); // Here's the data we're putting in those question marks
				setParameter(stmt, 2, project.getEstimatedHours(), BigDecimal.class);
				setParameter(stmt, 3, project.getActualHours(), BigDecimal.class);
				setParameter(stmt, 4, project.getDifficulty(), Integer.class);
				setParameter(stmt, 5, project.getNotes(), String.class);
				
				stmt.executeUpdate(); // Now replace those question marks
				
				Integer projectId = getLastInsertId(conn, PROJECT_TABLE); // get the primary key (project_id) so we can tell ProjectsApp what's up
				commitTransaction(conn); // Send it to the database!
				
				project.setProjectId(projectId); // Store the primary key in the project object
				return project; // And return it
			}
			catch(Exception e) {
				System.out.print("Oops! ");
				rollbackTransaction(conn); // Something broke, cancel and return the db to its prior state
				throw new DbException(e);
			}
		} 
		catch(SQLException e) { // Connection failed (or something similar)
			throw new DbException(e);
		}
	}

	public List<Project> fetchAllProjects() {
		
		// @formatter:off
		String sql = "" // We're generating our SQL query
				+ "SELECT * FROM " + PROJECT_TABLE + " "
				+ "ORDER BY project_name";
		// @formatter:on
		
		try(Connection conn = DbConnection.getConnection()) { // Starting the connection
			startTransaction(conn); // Trying to access the db
			
			try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Getting our prepared statement ready
				try(ResultSet rs = stmt.executeQuery()) { // Getting the data back out of the query
					List<Project> projects = new LinkedList<>(); // Create a list to put the result in
					
					while(rs.next()) { // While we have results to parse...
						projects.add(extract(rs, Project.class)); // Extract and put it in our project list
					}
					return projects; // Here's your project list sir
				}
			}
			catch(Exception e) {
				System.out.print("Oops! ");
				rollbackTransaction(conn); // Something broke, cancel and return the db to its prior state
				throw new DbException(e);
				}
			}
		catch(SQLException e) { // Connection failed (or something similar)
			throw new DbException(e);
			}
		}


	
	private List<Category> fetchCategoriesForProject(Connection conn, Integer projectId) {
		// @formatter:off
		String sql = "" // Once more into the breach
				+ "SELECT c.* FROM " + CATEGORY_TABLE + " c " // Grabbing all categories with the wildcard
				+ "JOIN " + PROJECT_CATEGORY_TABLE + " pc USING (category_id) " // Looking in other tables
				+ "WHERE project_id = ?"; // Match our given project
		// @formatter:on
		
		try(PreparedStatement stmt = conn.prepareStatement(sql)) { // We should already be connected, so we can just prep the statement now
			setParameter(stmt, 1, projectId, Integer.class); // Replace the question mark with the appropriate ID
			
			try(ResultSet rs = stmt.executeQuery()) { // Get data back out
				List<Category> categories = new LinkedList<>(); // Create a category list.
				
				while(rs.next()) { // Loop through all the data
					categories.add(extract(rs, Category.class)); // Pull the data out, put it in the list
				}
				return categories; // Return the data
			}
		}
		catch(SQLException e) { // General error or some such
			throw new DbException(e); 
		}
	}
	
	private List<Step> fetchStepsForProject(Connection conn, Integer projectId) throws SQLException { // Doing a throw here avoids a catch block later
		String sql = "SELECT * FROM " + STEP_TABLE + " WHERE project_id = ?"; // Grab everything in the step table matching our project
		
		try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Again, already connected, so start preparing
			setParameter(stmt, 1, projectId, Integer.class); // Replace our question mark
			
			try(ResultSet rs = stmt.executeQuery()) { // Get data back out
				List<Step> steps = new LinkedList<>(); // Create a list to put it in
				
				while(rs.next()) { // Loop through all the data
					steps.add(extract(rs, Step.class)); // Pull the data out, put it in the list
				}
				return steps; // Return the data
			}
		}
	} // No catch needed
	
	private List<Material> fetchMaterialsForProject(Connection conn, Integer projectId) throws SQLException { // Here we go again
		String sql = "SELECT * FROM " + MATERIAL_TABLE + " WHERE project_id = ?"; // Grab everything in the material table matching our project
		
		try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Again, already connected, so start preparing
			setParameter(stmt, 1, projectId, Integer.class); // Replace our question mark
		
			try(ResultSet rs = stmt.executeQuery()) { // Get data back out
				List<Material> materials = new LinkedList<>(); // Create a list to put it in
				
				while(rs.next()) { // Loop through all the data
					materials.add(extract(rs, Material.class)); // Pull the data out, put it in the list
				}
				return materials; // Return the data
			}
		}
		
	}

	public boolean modifyProjectDetails(Project project) { // Time to update a project. It's similar to creating one.
		// @formatter:off
		String sql = "" // We're generating our SQL query
				+ "UPDATE " + PROJECT_TABLE + " SET " // Using the update query
				+ "project_name = ?, "
				+ "estimated_hours = ?, "
				+ "actual_hours = ?, "
				+ "difficulty = ?, "
				+ "notes = ? "
				+ "WHERE project_id = ?"; // We have to match the project ID so it knows which one we're updating
		// @formatter:on
		
		try(Connection conn = DbConnection.getConnection()) { // Starting the connection
			startTransaction(conn); // Trying to access the db
			
			try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Getting our prepared statement ready so we can replace the question marks
				setParameter(stmt, 1, project.getProjectName(), String.class); // Here's the data we're putting in those question marks
				setParameter(stmt, 2, project.getEstimatedHours(), BigDecimal.class);
				setParameter(stmt, 3, project.getActualHours(), BigDecimal.class);
				setParameter(stmt, 4, project.getDifficulty(), Integer.class);
				setParameter(stmt, 5, project.getNotes(), String.class);
				setParameter(stmt, 6, project.getProjectId(), Integer.class);
				
		        boolean updated = stmt.executeUpdate() == 1; // Seems we only have to call execute update once. This will also set the boolean true or false.
		        commitTransaction(conn); // Send it to the database!

		        return updated; // Return the boolean as per instructions
			}
			catch(Exception e) {
				System.out.print("Oops! ");
				rollbackTransaction(conn); // Something broke, cancel and return the db to its prior state
				throw new DbException(e);
			}
		} 
		catch(SQLException e) { // Connection failed (or something similar)
			throw new DbException(e);
		}
	}

	public boolean deleteProject(Integer projectId) {
		String sql = "DELETE FROM " + PROJECT_TABLE + " WHERE project_id = ?";
		
		try(Connection conn = DbConnection.getConnection()) { // Starting the connection
			startTransaction(conn); // Trying to access the db
			
			try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Getting our prepared statement ready so we can replace the question marks
				setParameter(stmt, 1, projectId, Integer.class); // Just the one
				
		        boolean deleted = stmt.executeUpdate() == 1; // Seems we only have to call execute update once. This will also set the boolean true or false.
		        commitTransaction(conn); // Send it to the database!

		        return deleted; // Return the boolean as per instructions
			}
			catch(Exception e) {
				System.out.print("Oops! ");
				rollbackTransaction(conn); // Something broke, cancel and return the db to its prior state
				throw new DbException(e);
			}
		} 
		catch(SQLException e) { // Connection failed (or something similar)
			throw new DbException(e);
		}
	}
}
