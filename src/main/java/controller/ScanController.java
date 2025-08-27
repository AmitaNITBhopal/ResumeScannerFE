package controller;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
/*import org.springframework.web.bind.annotation.RestController;*/
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.annotation.MultipartConfig;
import model.ScoreResponse;
import model.UserData;

@Controller
//@MultipartConfig(fileSizeThreshold = 5242880) // 5MB
public class ScanController {

	@Value("${uploadServiceUri}")
	private String uploadServiceUri;
	
	@PostMapping("/fileupload")
	public String handleFileUpload(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
		System.out.println("Inside handleFileUpload");

		String newFileName = "";
		String messageStr = validate(file);
		if(messageStr.isEmpty()) {
			newFileName = upload(file);
		}
		System.out.println("messageStr is : " + messageStr);
		redirectAttributes.addFlashAttribute("message", "Filename : " + file.getOriginalFilename());  
		redirectAttributes.addFlashAttribute("message1", "Message : " + messageStr + "!");
		redirectAttributes.addFlashAttribute("newFileName", newFileName);
		
		return "redirect:/";
	}
	
	public String validate(MultipartFile file) {
		String ret = "";
		System.out.println("Name of file is : " + file.getOriginalFilename());
		
		//check file type and size
		if(file.getSize() > 2000000) {
			return "File Size is greater than 2 Mb";
		} else {
			String name = file.getOriginalFilename();
			if (name == null) {
				ret = "Empty file name";
		        return ret;
		    }
			
		    int dotIndex = name.lastIndexOf(".");
		    if (dotIndex > 0) {
		        String suffix = name.substring(dotIndex + 1);
		        System.out.println("suffix of file is : " + suffix);
		        if(suffix.equalsIgnoreCase("pdf")
		        		|| suffix.equalsIgnoreCase("doc")
		        		|| suffix.equalsIgnoreCase("docx")
		        		|| suffix.equalsIgnoreCase("txt")) {
		        	ret = "";
		        } else {
		        	ret = "This file type is not allowed";
		        }
		    } else {
		    	ret = "Please enter a valid file";
		    }
		}
		
		return ret;
	}
	
	public String upload(MultipartFile file) {
		
		String response = "";
		
		MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
		form.add("file", file.getResource());
        try {	
				RestClient restClient = RestClient.create(); 
				response = restClient.post() 
						.uri(uploadServiceUri) 
						.accept(MediaType.APPLICATION_JSON)
						.header("Content-Type", MediaType.MULTIPART_FORM_DATA_VALUE)
						.body(form) 
						.retrieve()
						.body(String.class); 
				System.out.println(response);
			 
		} catch (Exception e) {
			e.printStackTrace();
		}
        
		return response;
	}

	@PostMapping("/scan")
	public String scan(@ModelAttribute("jd") String jdText, 
						@ModelAttribute("uploadedFileName") String resumeText, 
						RedirectAttributes redirectAttributes) {
		System.out.println("Inside scan");
		//System.out.println(resumeText); 
		//System.out.println(resumeText); 
		resumeText = "JOB SKILLS   Amita Singh   PMP, PSM-1   Vice President - Engineering   (19+ Years)   Email: amitapalsingh.nl@gmail.com    Address: Utrecht, Netherlands   Phone: +31 645471700   LinkedIn: https://www.linkedin.com/in/amitapalsingh   GitHub: https://github.com/AmitaNITBhopal   ● IT Program Manager with a proven track record in financial services, leading development    teams and delivering large-scale digital transformations over 19+ years.   ● Led the development of a digital loan application platform for Axis bank, which processed   55% of all loan applications and disbursed €60M+ in a single quarter.   ● Skilled in Agile leadership, system integration, and cloud (Azure) with a passion for building   high-performing teams and driving measurable business outcomes.   ● Actively contribute to implementation, architectural design, and deployment of web and   mobile applications using Java, microservices architecture and Azure.   ● Implemented a secure module for digital signature and KYC document";
		sendScanRequest(jdText, resumeText);
		
		return "redirect:/";
	}
	
	public String sendScanRequest(String jdText, String resumeText) {
		
		UserData data = new UserData(jdText, resumeText);
		System.out.println("data is : " + data);
		
		URI uri;
		
		ScoreResponse scoreResponse;
		try {
			
			RestClient restClient = RestClient.create();
			scoreResponse = restClient.post()
								.uri("http://localhost:5000/service")
								.body(data)
								.retrieve()
								.body(ScoreResponse.class);
								
			System.out.println(scoreResponse);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return "";
	}

}
