package ma.bros.askwassagi.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter@Setter
@AllArgsConstructor
public class ChatResponseDto {

    private String question;
    private String answer;

    public ChatResponseDto() {
    }
}