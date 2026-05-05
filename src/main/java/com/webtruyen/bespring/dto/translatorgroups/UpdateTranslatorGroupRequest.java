package com.webtruyen.bespring.dto.translatorgroups;

import lombok.Data;

import java.util.List;

@Data
public class UpdateTranslatorGroupRequest {
    private String id;
    private String groupName;
    private String groupDescription;
    private String groupImgUrl;
    private String groupStatus;
    private List<String> users;
    private List<String> books;
}
