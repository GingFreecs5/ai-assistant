package ma.bros.askwassagi.dtos;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;
@RequiredArgsConstructor
@Data
public class EvalTestCase {
    private final String name;
    private final String question;
    private final List<String> mustContain;     // keywords expected in answer
    private final List<String> mustNotContain;
}
