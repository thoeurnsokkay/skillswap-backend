// package com.skillswap.model.entity;

// import jakarta.persistence.*;
// import lombok.Data;
// import java.time.LocalDateTime;

// @Entity
// @Table(name = "resources")
// @Data
// public class Resource {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @Column(name = "match_id")
//     private Long matchId;

//     @Column(name = "uploader_id")
//     private Long uploaderId;

//     @Column(name = "file_name")
//     private String fileName;

//     @Column(name = "file_url")
//     private String fileUrl;

//     @Column(name = "file_type")
//     private String fileType;

//     @Column(name = "file_size")
//     private String fileSize;

//     @Column(name = "created_at")
//     private LocalDateTime createdAt;
// }


package com.skillswap.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "resources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id")
    private Long matchId;

    @Column(name = "uploader_id")
    private Long uploaderId;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_url")
    private String fileUrl;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_size")
    private String fileSize;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}