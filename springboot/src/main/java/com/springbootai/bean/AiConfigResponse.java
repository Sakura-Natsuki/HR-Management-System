package com.springbootai.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiConfigResponse {
    private boolean configured;
    private String maskedKey;
    private String mode;
    private String model;
}
