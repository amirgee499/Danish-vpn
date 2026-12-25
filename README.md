# Danish VPN
Android WireGuard client. Import a private WireGuard configuration, authorize Android VPN, connect or disconnect. Profile is in memory only. Tunnel state is not proof of a working internet connection. No kill switch or production signing included.
Build via GitHub Actions or Android Studio with JDK 17, SDK 35, Gradle 8.11.1. The workflow publishes a debug APK. Never commit private keys or client profiles.
A live authorized WireGuard server is required. Check handshake, public IP, DNS, IPv6 routing and network loss before relying on it. Source is not yet device-tested.
WireGuard tunnel library: https://www.wireguard.com/
