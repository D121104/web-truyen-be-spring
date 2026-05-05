package com.webtruyen.bespring.dto.translatorgroups;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateTranslatorGroupRequest {
    @NotBlank
    private String groupName;

    @NotBlank
    private String groupDescription;

    @NotBlank
    private String groupImgUrl;
}
