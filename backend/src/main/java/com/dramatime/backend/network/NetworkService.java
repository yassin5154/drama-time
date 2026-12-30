package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.CreateNetworkRequest;
import com.dramatime.backend.network.dto.NetworkResponse;
import com.dramatime.backend.network.dto.UpdateNetworkRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class NetworkService {

    private final NetworkRepository networkRepository;

    public NetworkService(NetworkRepository networkRepository) {
        this.networkRepository = networkRepository;
    }

    @Transactional(readOnly = true)
    public List<NetworkResponse> getAllNetworks() {
        return networkRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NetworkResponse getNetworkById(UUID id) {
        Network network = findActiveNetwork(id);
        return toResponse(network);
    }

    public NetworkResponse createNetwork(CreateNetworkRequest request) {
        String slug = normalizeSlug(request.slug());

        if (networkRepository.existsBySlugIgnoreCase(slug)) {
            throw new IllegalArgumentException(
                    "A network with this slug already exists"
            );
        }

        Network network = new Network();
        network.setName(request.name().trim());
        network.setSlug(slug);
        network.setCountryCode(normalizeCountryCode(request.countryCode()));
        network.setNetworkType(request.networkType());
        network.setLogoUrl(request.logoUrl());
        network.setWebsiteUrl(request.websiteUrl());
        network.setActive(true);

        Network savedNetwork = networkRepository.saveAndFlush(network);

        return toResponse(savedNetwork);
    }

    public NetworkResponse updateNetwork(
            UUID id,
            UpdateNetworkRequest request
    ) {
        Network network = findActiveNetwork(id);
        String slug = normalizeSlug(request.slug());

        if (networkRepository.existsBySlugIgnoreCaseAndIdNot(slug, id)) {
            throw new IllegalArgumentException(
                    "A network with this slug already exists"
            );
        }

        network.setName(request.name().trim());
        network.setSlug(slug);
        network.setCountryCode(normalizeCountryCode(request.countryCode()));
        network.setNetworkType(request.networkType());
        network.setLogoUrl(request.logoUrl());
        network.setWebsiteUrl(request.websiteUrl());

        Network updatedNetwork = networkRepository.saveAndFlush(network);

        return toResponse(updatedNetwork);
    }

    public void deactivateNetwork(UUID id) {
        Network network = findActiveNetwork(id);
        network.setActive(false);
        networkRepository.save(network);
    }

    private Network findActiveNetwork(UUID id) {
        return networkRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NetworkNotFoundException(
                        "Network not found"
                ));
    }

    private String normalizeSlug(String slug) {
        return slug.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", "-");
    }

    private String normalizeCountryCode(String countryCode) {
        if (countryCode == null || countryCode.isBlank()) {
            return null;
        }

        return countryCode.trim().toUpperCase(Locale.ROOT);
    }

    private NetworkResponse toResponse(Network network) {
        return new NetworkResponse(
                network.getId(),
                network.getName(),
                network.getSlug(),
                network.getCountryCode(),
                network.getNetworkType(),
                network.getLogoUrl(),
                network.getWebsiteUrl(),
                network.isActive(),
                network.getCreatedAt(),
                network.getUpdatedAt()
        );
    }
}