package com.mzt.note.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {

    private String token;
    private Integer userId;
    private String username;
    private String nickname;
}
