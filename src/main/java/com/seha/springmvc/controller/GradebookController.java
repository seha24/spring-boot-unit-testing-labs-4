package com.seha.springmvc.controller;

import com.seha.springmvc.models.*;
import com.seha.springmvc.models.Gradebook;
import com.seha.springmvc.service.StudentAndGradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class GradebookController {

	@Autowired
	private Gradebook gradebook;


	@Autowired
	private StudentAndGradeService studentService;


	@RequestMapping(value = "/", method = RequestMethod.GET)
	public String getStudents(Model model) {

		Iterable<CollegeStudent> collegeStudents = studentService.getGradeBook();
		model.addAttribute("students", collegeStudents);

		return "index";
	}

	@PostMapping(value = "/")
	public String createStudent(@ModelAttribute("student") CollegeStudent student,
								Model model)
	{
		studentService.createStudent(student.getFirstname(),
				student.getLastname(),
				student.getEmailAddress());

		Iterable<CollegeStudent> collegeStudents = studentService.getGradeBook();
		model.addAttribute("students", collegeStudents);


		return "index";
	}

	@GetMapping("/delete/student/{id}")
	public String deleteStudent(@PathVariable int id, Model model){

		if(!studentService.checkIfStudentIsNull(id))
		{
			return "error";
		}


		studentService.deleteStudent(id);

		Iterable<CollegeStudent> collegeStudents = studentService.getGradeBook();
		model.addAttribute("students", collegeStudents);

		return "index";
	}

	@GetMapping("/studentInformation/{id}")
		public String studentInformation(@PathVariable int id, Model model) {

		double mathAverage = 0.0;
		double scienceAverage = 0.0;
		double historyAverage = 0.0;

		if(!studentService.checkIfStudentIsNull(id)){
			return "error";
		}

		GradebookCollegeStudent studentEntity = studentService.studentInformation(id);

		model.addAttribute("student", studentEntity);

		if (!studentEntity.getStudentGrades().getMathGradeResults().isEmpty()) {
			mathAverage = studentEntity.getStudentGrades()
					.findGradePointAverage(studentEntity.getStudentGrades().getMathGradeResults());
			model.addAttribute("mathAverage", mathAverage);
		} else {
			model.addAttribute("mathAverage", "N/A");
		}

		if (!studentEntity.getStudentGrades().getScienceGradeResults().isEmpty()) {
			scienceAverage = studentEntity.getStudentGrades()
					.findGradePointAverage(studentEntity.getStudentGrades().getScienceGradeResults());
			model.addAttribute("scienceAverage", scienceAverage);
		} else {
			model.addAttribute("scienceAverage", "N/A");
		}

		if (!studentEntity.getStudentGrades().getHistoryGradeResults().isEmpty()) {
			historyAverage = studentEntity.getStudentGrades()
					.findGradePointAverage(studentEntity.getStudentGrades().getHistoryGradeResults());
			model.addAttribute("historyAverage", historyAverage);
		} else {
			model.addAttribute("historyAverage", "N/A");
		}

		return "studentInformation";
	}

	@PostMapping(value = "/grades")
	public String createGrade(@RequestParam("grade") double grade,
	                          @RequestParam("gradeType") String gradeType,
	                          @RequestParam("studentId") int studentId,
							  Model model)
	{
		if(!studentService.checkIfStudentIsNull(studentId)){
			return "error";
		}

		boolean success = studentService.createGrade(grade,studentId,gradeType);

		if (!success){
			return "error";
		}


		double mathAverage = 0.0;
		double scienceAverage = 0.0;
		double historyAverage = 0.0;

		GradebookCollegeStudent studentEntity = studentService.studentInformation(studentId);

		model.addAttribute("student", studentEntity);

		if (!studentEntity.getStudentGrades().getMathGradeResults().isEmpty()) {
			mathAverage = studentEntity.getStudentGrades()
					.findGradePointAverage(studentEntity.getStudentGrades().getMathGradeResults());
			model.addAttribute("mathAverage", mathAverage);
		} else {
			model.addAttribute("mathAverage", "N/A");
		}

		if (!studentEntity.getStudentGrades().getScienceGradeResults().isEmpty()) {
			scienceAverage = studentEntity.getStudentGrades()
					.findGradePointAverage(studentEntity.getStudentGrades().getScienceGradeResults());
			model.addAttribute("scienceAverage", scienceAverage);
		} else {
			model.addAttribute("scienceAverage", "N/A");
		}

		if (!studentEntity.getStudentGrades().getHistoryGradeResults().isEmpty()) {
			historyAverage = studentEntity.getStudentGrades()
					.findGradePointAverage(studentEntity.getStudentGrades().getHistoryGradeResults());
			model.addAttribute("historyAverage", historyAverage);
		} else {
			model.addAttribute("historyAverage", "N/A");
		}

		return "studentInformation";
	}








}
