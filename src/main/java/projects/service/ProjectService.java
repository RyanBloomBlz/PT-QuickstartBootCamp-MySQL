package projects.service;

import java.util.List;
import java.util.NoSuchElementException;
import projects.dao.ProjectDao;
import projects.entity.Project;
import projects.exception.DbException;

public class ProjectService {
	
	private ProjectDao projectDao = new ProjectDao(); // Create a new DAO object

	public Project addProject(Project project) {
		return projectDao.insertProject(project); // We are basically just passing most of these off to the DAO
	}

	public List<Project> fetchAllProjects() {
		return projectDao.fetchAllProjects();
	}

	public Project fetchProjectById(Integer projectId) {
		return projectDao.fetchProjectById(projectId).orElseThrow( // Pass off to the DAO, unless the number is bogus
				() -> new NoSuchElementException( // If it is, throw an exception
				"Project with project ID=" + projectId 
				+ " does not exist."));
	}

	public void modifyProjectDetails(Project project) {
		if (!projectDao.modifyProjectDetails(project)) { 
			throw new DbException("Project with ID=" + project.getProjectId() + " does not exist."); // A different, cleaner way to throw for a bogus number
		}
	}

	public void deleteProject(Integer projectId) {
		if (!projectDao.deleteProject(projectId)) { 
			throw new DbException("Project with ID=" + projectId + " does not exist.");
		}
	}

}
