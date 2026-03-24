package com.example.trafficbot.service;

import com.example.trafficbot.entity.IpAddress;
import com.example.trafficbot.repository.IpAddressRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class IpAddressPoolService {

    private final IpAddressRepository ipAddressRepository;
    private final Random random = new Random();

    public IpAddressPoolService(IpAddressRepository ipAddressRepository) {
        this.ipAddressRepository = ipAddressRepository;
    }

    public String getRandomIpAddress() {
        IpAddress ipAddress = ipAddressRepository.findRandomActive();
        if (ipAddress != null) {
            return ipAddress.getIpAddress();
        }
        List<IpAddress> allActive = ipAddressRepository.findByActiveTrue();
        if (!allActive.isEmpty()) {
            return allActive.get(random.nextInt(allActive.size())).getIpAddress();
        }
        throw new RuntimeException("No active IP addresses found in database");
    }

    public List<String> getAllIpAddresses() {
        return ipAddressRepository.findByActiveTrue().stream()
                .map(IpAddress::getIpAddress)
                .toList();
    }
}
