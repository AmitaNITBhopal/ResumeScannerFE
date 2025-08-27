package model;

import org.springframework.stereotype.Component;

import lombok.*;

@Component("UserData")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @ToString
public class UserData {

	private String jdtext;
	private String resumetext;
	
}
