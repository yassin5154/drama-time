package com.dramatime.backend.media;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.media.dto.CreateMediaAssetRequest;
import com.dramatime.backend.media.dto.MediaAssetResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

@WebMvcTest(MediaAssetController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class MediaAssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MediaAssetService mediaAssetService;

    @MockitoBean
    private UserRepository userRepository;

    private final UUID userId = UUID.randomUUID();
    private final UUID mediaAssetId = UUID.randomUUID();

    private void mockAuthenticatedUser() {
        User user = mock(User.class);

        when(user.getId()).thenReturn(userId);
        when(userRepository.findByUsername("testuser"))
                .thenReturn(java.util.Optional.of(user));
    }

    private MediaAssetResponse createResponse() {
        return new MediaAssetResponse(
                mediaAssetId,
                userId,
                "poster.jpg",
                "https://example.com/poster.jpg",
                "media/poster.jpg",
                MediaType.IMAGE,
                "image/jpeg",
                102400L,
                OffsetDateTime.now()
        );
    }

    @Test
    @org.springframework.security.test.context.support.WithMockUser(username = "testuser")
    void getUserMediaAssetsShouldReturnMediaAssets() throws Exception {
        mockAuthenticatedUser();

        MediaAssetResponse response = createResponse();

        when(mediaAssetService.getUserMediaAssets(userId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(mediaAssetId.toString()))
                .andExpect(jsonPath("$[0].fileName").value("poster.jpg"))
                .andExpect(jsonPath("$[0].mediaType").value("IMAGE"))
                .andExpect(jsonPath("$[0].mimeType").value("image/jpeg"))
                .andExpect(jsonPath("$[0].fileSize").value(102400));

        verify(mediaAssetService).getUserMediaAssets(userId);
    }

    @Test
    void getUserMediaAssetsByTypeShouldReturnFilteredMediaAssets() throws Exception {
        mockAuthenticatedUser();

        MediaAssetResponse response = createResponse();

        when(mediaAssetService.getUserMediaAssetsByType(userId, MediaType.IMAGE))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/media-assets/type/IMAGE")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fileName").value("poster.jpg"))
                .andExpect(jsonPath("$[0].mediaType").value("IMAGE"));

        verify(mediaAssetService).getUserMediaAssetsByType(userId, MediaType.IMAGE);
    }

    @Test
    void createMediaAssetShouldReturnCreatedMediaAsset() throws Exception {
        mockAuthenticatedUser();

        MediaAssetResponse response = createResponse();

        when(mediaAssetService.createMediaAsset(
                eq(userId),
                any(CreateMediaAssetRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "poster.jpg",
                                "fileUrl": "https://example.com/poster.jpg",
                                "storageKey": "media/poster.jpg",
                                "mediaType": "IMAGE",
                                "mimeType": "image/jpeg",
                                "fileSize": 102400
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(mediaAssetId.toString()))
                .andExpect(jsonPath("$.fileName").value("poster.jpg"))
                .andExpect(jsonPath("$.mediaType").value("IMAGE"));

        verify(mediaAssetService).createMediaAsset(
                eq(userId),
                any(CreateMediaAssetRequest.class)
        );
    }

    @Test
    void getMediaAssetShouldReturnMediaAsset() throws Exception {
        mockAuthenticatedUser();

        MediaAssetResponse response = createResponse();

        when(mediaAssetService.getMediaAsset(mediaAssetId, userId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/media-assets/{mediaAssetId}", mediaAssetId)
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mediaAssetId.toString()))
                .andExpect(jsonPath("$.fileName").value("poster.jpg"))
                .andExpect(jsonPath("$.storageKey").value("media/poster.jpg"));

        verify(mediaAssetService).getMediaAsset(mediaAssetId, userId);
    }

    @Test
    void deleteMediaAssetShouldReturnNoContent() throws Exception {
        mockAuthenticatedUser();

        doNothing().when(mediaAssetService)
                .deleteMediaAsset(mediaAssetId, userId);

        mockMvc.perform(delete("/api/v1/media-assets/{mediaAssetId}", mediaAssetId)
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        )))
                .andExpect(status().isNoContent());

        verify(mediaAssetService).deleteMediaAsset(mediaAssetId, userId);
    }

    @Test
    void createMediaAssetShouldReturnBadRequestWhenFileNameIsBlank() throws Exception {
        mockAuthenticatedUser();

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "",
                                "fileUrl": "https://example.com/poster.jpg",
                                "storageKey": "media/poster.jpg",
                                "mediaType": "IMAGE",
                                "mimeType": "image/jpeg",
                                "fileSize": 102400
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(mediaAssetService, never())
                .createMediaAsset(any(), any());
    }

    @Test
    void createMediaAssetShouldReturnBadRequestWhenFileSizeIsZero() throws Exception {
        mockAuthenticatedUser();

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "poster.jpg",
                                "fileUrl": "https://example.com/poster.jpg",
                                "storageKey": "media/poster.jpg",
                                "mediaType": "IMAGE",
                                "mimeType": "image/jpeg",
                                "fileSize": 0
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(mediaAssetService, never())
                .createMediaAsset(any(), any());
    }

    @Test
    void createMediaAssetShouldReturnBadRequestWhenMediaTypeIsMissing() throws Exception {
        mockAuthenticatedUser();

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "poster.jpg",
                                "fileUrl": "https://example.com/poster.jpg",
                                "storageKey": "media/poster.jpg",
                                "mimeType": "image/jpeg",
                                "fileSize": 102400
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(mediaAssetService, never())
                .createMediaAsset(any(), any());
    }

    @Test
    void createMediaAssetShouldReturnBadRequestWhenFileUrlIsMissing() throws Exception {
        mockAuthenticatedUser();

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "poster.jpg",
                                "storageKey": "media/poster.jpg",
                                "mediaType": "IMAGE",
                                "mimeType": "image/jpeg",
                                "fileSize": 102400
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(mediaAssetService, never())
                .createMediaAsset(any(), any());
    }

    @Test
    void createMediaAssetShouldReturnBadRequestWhenStorageKeyIsMissing() throws Exception {
        mockAuthenticatedUser();

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "poster.jpg",
                                "fileUrl": "https://example.com/poster.jpg",
                                "mediaType": "IMAGE",
                                "mimeType": "image/jpeg",
                                "fileSize": 102400
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(mediaAssetService, never())
                .createMediaAsset(any(), any());
    }

    @Test
    void createMediaAssetShouldReturnBadRequestWhenMimeTypeIsMissing() throws Exception {
        mockAuthenticatedUser();

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "poster.jpg",
                                "fileUrl": "https://example.com/poster.jpg",
                                "storageKey": "media/poster.jpg",
                                "mediaType": "IMAGE",
                                "fileSize": 102400
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(mediaAssetService, never())
                .createMediaAsset(any(), any());
    }

    @Test
    void createMediaAssetShouldReturnBadRequestWhenMediaTypeIsInvalid() throws Exception {
        mockAuthenticatedUser();

        mockMvc.perform(post("/api/v1/media-assets")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        ))
                        .contentType("application/json")
                        .content("""
                            {
                                "fileName": "poster.jpg",
                                "fileUrl": "https://example.com/poster.jpg",
                                "storageKey": "media/poster.jpg",
                                "mediaType": "AUDIO",
                                "mimeType": "image/jpeg",
                                "fileSize": 102400
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(mediaAssetService, never())
                .createMediaAsset(any(), any());
    }

    @Test
    void getMediaAssetShouldReturnNotFoundWhenMediaAssetDoesNotExist() throws Exception {
        mockAuthenticatedUser();

        when(mediaAssetService.getMediaAsset(mediaAssetId, userId))
                .thenThrow(new MediaAssetNotFoundException("Media asset not found"));

        mockMvc.perform(get("/api/v1/media-assets/{mediaAssetId}", mediaAssetId)
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        )))
                .andExpect(status().isNotFound());

        verify(mediaAssetService).getMediaAsset(mediaAssetId, userId);
    }

    @Test
    void deleteMediaAssetShouldReturnNotFoundWhenMediaAssetDoesNotExist() throws Exception {
        mockAuthenticatedUser();

        doThrow(new MediaAssetNotFoundException("Media asset not found"))
                .when(mediaAssetService)
                .deleteMediaAsset(mediaAssetId, userId);

        mockMvc.perform(delete("/api/v1/media-assets/{mediaAssetId}", mediaAssetId)
                        .principal(new UsernamePasswordAuthenticationToken(
                                "testuser",
                                null,
                                AuthorityUtils.createAuthorityList("ROLE_USER")
                        )))
                .andExpect(status().isNotFound());

        verify(mediaAssetService).deleteMediaAsset(mediaAssetId, userId);
    }


}
