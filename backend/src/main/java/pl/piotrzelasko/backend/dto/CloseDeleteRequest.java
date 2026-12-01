package pl.piotrzelasko.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CloseDeleteRequest {
    List<String> issues;
}
