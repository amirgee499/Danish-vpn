# Single-device VPN server
Use a dedicated Ubuntu 22.04/24.04 VPS, public IPv4, root and WireGuard support. Review firewall settings first. Run sudo bash install.sh PUBLIC_IPV4_OR_DNS. Allow UDP 51820 inbound on the cloud firewall, keep SSH restricted. Transfer /root/danish-client.conf securely to Android and import it. Never upload keys to GitHub.
Verify wg show danish, public IP, DNS, IPv6 and reconnect. IPv6 is deliberately not forwarded. No live server deployment performed. Stop using sudo systemctl disable --now wg-quick@danish.
