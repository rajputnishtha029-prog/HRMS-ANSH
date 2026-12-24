package com.example.hrapp.controller;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.hrapp.dto.AdminLoginDto;
import com.example.hrapp.dto.EnquiryDto;
import com.example.hrapp.dto.JobSeekerDto;
import com.example.hrapp.model.AdminLogin;
import com.example.hrapp.model.Enquiry;
import com.example.hrapp.model.JobSeeker;
import com.example.hrapp.repo.AdminLoginRepo;
import com.example.hrapp.repo.EnquiryRepo;
import com.example.hrapp.repo.JobSeekerRepo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {
	
	@Autowired 
	EnquiryRepo erepo;
	@Autowired
	JobSeekerRepo jsrepo;
	@Autowired
	AdminLoginRepo alrepo;
	
	@GetMapping("/")
	public String showIndex() {
		return "index";
	}
	@GetMapping("/aboutus")
	public String showAboutUs() {
		return "aboutus";
	}
	@GetMapping("/registration")
	public String registration(Model model) {
		JobSeekerDto jdto=new JobSeekerDto();
		model.addAttribute("jdto", jdto);
		return "registration";
	}
	@GetMapping("/login")
	public String login() {
		
		return "login";
	}
	@GetMapping("/contact")
	public String contact(Model model) {
		EnquiryDto edto=new EnquiryDto();
		model.addAttribute("edto", edto);
		return "contact";
	}
	@PostMapping("/contact")
	public String saveEnquiry(@ModelAttribute EnquiryDto edto, RedirectAttributes attrib) {
		Enquiry enq=new Enquiry();
		enq.setName(edto.getName());
		enq.setContactno(edto.getContactno());
		enq.setEmailaddress(edto.getEmailaddress());
		enq.setEnquirytext(edto.getEnquirytext());
		erepo.save(enq);
		attrib.addFlashAttribute("msg", "Enquiry is saved successfully");
		return "redirect:/contact";
	}
	@PostMapping("/registration")
	public String saveJobSeeker(@ModelAttribute JobSeekerDto jdto, RedirectAttributes attrib) throws java.io.IOException {
		if(jsrepo.existsById(jdto.getEmailaddress())) {
			attrib.addFlashAttribute("msg", "Email already registered!");
			return "redirect:/registration";
		}
		var file=jdto.getResume();
		if(file==null || file.isEmpty() || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
			attrib.addFlashAttribute("msg", "Please upload resume in PDF format");
			return "redirect:/registration";
		}
		String filename=java.util.UUID.randomUUID()+".pdf";
		java.nio.file.Path folder=java.nio.file.Paths.get("resumes");
		java.nio.file.Files.createDirectories(folder);
		java.nio.file.Files.copy(file.getInputStream(), folder.resolve(filename));

		JobSeeker js=new JobSeeker();
		js.setName(jdto.getName());
		js.setGender(jdto.getGender());
		js.setAddress(jdto.getAddress());
		js.setContactno(jdto.getContactno());
		js.setEmailaddress(jdto.getEmailaddress());
		js.setQualification(jdto.getQualification());
		js.setExperience(jdto.getExperience());
		js.setKeyskills(jdto.getKeyskills());
		js.setPassword(jdto.getPassword());
		js.setResume(filename);
		js.setRegdate(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
		jsrepo.save(js);
		attrib.addFlashAttribute("msg", "Jobseeker details is saved successfully");
		return "redirect:/registration";
	}
	@PostMapping("/login")
	public String loginUser(HttpServletRequest request, RedirectAttributes attrib, HttpSession session) {
		String emailaddress=request.getParameter("emailaddress");
		String password=request.getParameter("password");
		JobSeeker user=jsrepo.findByEmailaddressAndPassword(emailaddress, password);
		if(user!=null) {
			//attrib.addFlashAttribute("msg", "Valid User");
			session.setAttribute("user", user);
			return "redirect:/user/userdash";
		}
		else {
			attrib.addFlashAttribute("msg", "Invaild User");
			return "redirect:/login";
		}	
	}
	@GetMapping("/adminlogin")
	public String adminLogin(Model model) {
		AdminLoginDto aldto=new AdminLoginDto();
		model.addAttribute("aldto", aldto);
		return "adminlogin";
	}
	@PostMapping("/adminlogin")
	public String validateAdminLogin(@ModelAttribute AdminLoginDto aldto, RedirectAttributes attrib, HttpSession session) {
		
		String adminid=aldto.getAdminid();
		String password=aldto.getPassword();
		AdminLogin admin=alrepo.findByAdminidAndPassword(adminid, password);
		if(admin!=null) {
			//attrib.addFlashAttribute("msg", "Valid User");
			session.setAttribute("admin", admin);
			return "redirect:/admin/admindash";
		}
		else {
			attrib.addFlashAttribute("msg", "Invalid User");
		}
		return "redirect:/adminlogin";
	}
}
