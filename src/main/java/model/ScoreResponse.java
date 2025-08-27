package model;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import lombok.*;

@Component("ScoreResponse")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @ToString
public class ScoreResponse {
	private ArrayList<String> missing_keywords;
	private String match_score;
	
}
