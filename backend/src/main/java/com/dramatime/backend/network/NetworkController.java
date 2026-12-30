package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.CreateNetworkRequest;
import com.dramatime.backend.network.dto.NetworkResponse;
import com.dramatime.backend.network.dto.UpdateNetworkRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/networks")
public class NetworkController {

    private final NetworkService networkService;

    public NetworkController(NetworkService networkService) {
        this.networkService = networkService;
    }

    @GetMapping
    public List<NetworkResponse> getAllNetworks() {
        return networkService.getAllNetworks();
    }

    @GetMapping("/{id}")
    public NetworkResponse getNetworkById(@PathVariable UUID id) {
        return networkService.getNetworkById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NetworkResponse createNetwork(
            @Valid @RequestBody CreateNetworkRequest request
    ) {
        return networkService.createNetwork(request);
    }

    @PutMapping("/{id}")
    public NetworkResponse updateNetwork(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateNetworkRequest request
    ) {
        return networkService.updateNetwork(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateNetwork(@PathVariable UUID id) {
        networkService.deactivateNetwork(id);
    }
}