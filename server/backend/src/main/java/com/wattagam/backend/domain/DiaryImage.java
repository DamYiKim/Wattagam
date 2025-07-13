package com.wattagam.backend.domain;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DiaryImage {

    @Id
    @GeneratedValue
    private UUID imageId;

    private UUID diaryId;

    @Lob
    private byte[] img;
}
