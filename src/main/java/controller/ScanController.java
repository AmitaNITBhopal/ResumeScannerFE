package controller;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
/*import org.springframework.web.bind.annotation.RestController;*/
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.annotation.MultipartConfig;

@Controller
@MultipartConfig(fileSizeThreshold = 5242880) // 5MB
public class ScanController {

	@Value("${uploadServiceUri}")
	private String uploadServiceUri;
	
	@PostMapping("/fileupload")
	public String handleFileUpload(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
		System.out.println("Inside handleFileUpload");

		String messageStr;
		if(upload(file)) {
			messageStr = "File successfully uploaded : ";
		}
		else {
			messageStr = "File not successfully uploaded : ";
		}
		
		redirectAttributes.addFlashAttribute("message", messageStr + file.getOriginalFilename() + "!");  
		 
		return "redirect:/";
	}
	
	public Boolean upload(MultipartFile file) {
		MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
		form.add("file", file.getResource());
        try {	
			RestClient restClient = RestClient.create();
			String remoteResponse = restClient.post()
										.uri(uploadServiceUri)
										.accept(MediaType.APPLICATION_JSON)
										.header("Content-Type", MediaType.MULTIPART_FORM_DATA_VALUE)// + "; boundary=----WebKitFormBoundaryG8vpVejPYc8E16By")
										.body(form)
										.retrieve()
										.body(String.class);
			System.out.println(remoteResponse);
		} catch (Exception e) {
			e.printStackTrace();
		}
        
		return true;
	}
}
