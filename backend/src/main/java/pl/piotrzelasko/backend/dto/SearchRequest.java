package pl.piotrzelasko.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SearchRequest {
    private String type;
    private String value;
}
