package com.dramatime.backend.news;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;

import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import com.dramatime.backend.production.ProductionRepository;

import com.dramatime.backend.news.dto.NewsResponse;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ProductionNewsServiceTest {
    @Mock
    private ProductionRepository productionRepository;

    @Mock
    private NewsRepository newsRepository;

    @Mock
    private ProductionNewsRepository productionNewsRepository;

    @InjectMocks
    private ProductionNewsService productionNewsService;

    @Test
    void linkNewsToProduction_shouldCreateAssociation() {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        Production production = mock(Production.class);
        News news = mock(News.class);

        when(production.getId()).thenReturn(productionId);
        when(news.getId()).thenReturn(newsId);

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        when(productionNewsRepository.existsByProductionIdAndNewsId(
                productionId, newsId
        )).thenReturn(false);

        productionNewsService.linkNewsToProduction(productionId, newsId);

        verify(productionRepository).findById(productionId);
        verify(newsRepository).findById(newsId);
        verify(productionNewsRepository)
                .existsByProductionIdAndNewsId(productionId, newsId);
        verify(productionNewsRepository).save(any(ProductionNews.class));
    }

    @Test
    void linkNewsToProduction_shouldThrowExceptionWhenProductionNotFound() {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> productionNewsService.linkNewsToProduction(productionId, newsId));

        verify(productionRepository).findById(productionId);
        verifyNoInteractions(newsRepository, productionNewsRepository);
    }

    @Test
    void linkNewsToProduction_shouldThrowExceptionWhenNewsNotFound() {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        Production production = mock(Production.class);

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.empty());

        assertThrows(NewsNotFoundException.class,
                () -> productionNewsService.linkNewsToProduction(productionId, newsId));

        verify(newsRepository).findById(newsId);
        verifyNoInteractions(productionNewsRepository);
    }

    @Test
    void linkNewsToProduction_shouldThrowExceptionWhenAssociationAlreadyExists() {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        Production production = mock(Production.class);
        News news = mock(News.class);

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        when(productionNewsRepository.existsByProductionIdAndNewsId(
                productionId, newsId
        )).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> productionNewsService.linkNewsToProduction(productionId, newsId));

        verify(productionNewsRepository)
                .existsByProductionIdAndNewsId(productionId, newsId);
        verify(productionNewsRepository, never()).save(any(ProductionNews.class));
    }

    @Test
    void unlinkNewsFromProduction_shouldDeleteAssociation() {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        ProductionNews association = mock(ProductionNews.class);

        when(productionNewsRepository.findByProductionIdAndNewsId(
                productionId, newsId
        )).thenReturn(Optional.of(association));

        productionNewsService.unlinkNewsFromProduction(productionId, newsId);

        verify(productionNewsRepository)
                .findByProductionIdAndNewsId(productionId, newsId);
        verify(productionNewsRepository).delete(association);
    }

    @Test
    void unlinkNewsFromProduction_shouldThrowExceptionWhenAssociationNotFound() {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        when(productionNewsRepository.findByProductionIdAndNewsId(
                productionId, newsId
        )).thenReturn(Optional.empty());

        assertThrows(ProductionNewsNotFoundException.class,
                () -> productionNewsService.unlinkNewsFromProduction(productionId, newsId));

        verify(productionNewsRepository)
                .findByProductionIdAndNewsId(productionId, newsId);
        verify(productionNewsRepository, never()).delete(any());
    }

    @Test
    void getNewsByProduction_shouldReturnLinkedNews() {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        News news = mock(News.class);
        ProductionNews association = mock(ProductionNews.class);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(association.getNews()).thenReturn(news);
        when(news.getId()).thenReturn(newsId);

        when(productionNewsRepository.findByProductionId(productionId))
                .thenReturn(List.of(association));

        List<NewsResponse> result =
                productionNewsService.getNewsByProduction(productionId);

        assertEquals(1, result.size());
        assertEquals(newsId, result.getFirst().id());

        verify(productionNewsRepository).findByProductionId(productionId);
    }

    @Test
    void getNewsByProduction_shouldThrowExceptionWhenProductionNotFound() {
        UUID productionId = UUID.randomUUID();

        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> productionNewsService.getNewsByProduction(productionId));

        verify(productionRepository).existsById(productionId);
        verifyNoInteractions(productionNewsRepository);
    }
}