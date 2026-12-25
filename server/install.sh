#!/usr/bin/env bash
# Fresh dedicated Ubuntu VPS only; run as root.
set -euo pipefail
umask 077
[[ $EUID == 0 ]] || { echo 'Run as root on your authorized VPS.' >&2; exit 1; }
endpoint=${1:-}
[[ $endpoint =~ ^[A-Za-z0-9][A-Za-z0-9.-]*$ ]] || { echo 'Usage: sudo bash install.sh PUBLIC_IPV4_OR_DNS' >&2; exit 1; }
[[ ! -e /etc/wireguard/danish.conf && ! -e /root/danish-client.conf && ! -e /etc/sysctl.d/90-danish-vpn.conf ]] || { echo 'Existing files; refusing overwrite.' >&2; exit 1; }
wan=$(ip -4 route show default | awk 'NR==1 {print $5}')
[[ $wan =~ ^[A-Za-z0-9_.-]+$ ]] || exit 1
apt-get update
apt-get install -y wireguard iptables
install -d -m 700 /etc/wireguard
server_private=$(wg genkey)
server_public=$(printf '%s\n' "$server_private" | wg pubkey)
client_private=$(wg genkey)
client_public=$(printf '%s\n' "$client_private" | wg pubkey)
psk=$(wg genpsk)
cat > /etc/wireguard/danish.conf <<CONF
[Interface]
Address = 10.73.52.1/24
ListenPort = 51820
PrivateKey = $server_private
PostUp = iptables -I INPUT -i $wan -p udp --dport 51820 -j ACCEPT; iptables -I FORWARD -i %i -o $wan -s 10.73.52.2/32 -j ACCEPT; iptables -I FORWARD -i $wan -o %i -d 10.73.52.2/32 -m conntrack --ctstate ESTABLISHED,RELATED -j ACCEPT; iptables -t nat -A POSTROUTING -s 10.73.52.2/32 -o $wan -j MASQUERADE
PostDown = iptables -D INPUT -i $wan -p udp --dport 51820 -j ACCEPT; iptables -D FORWARD -i %i -o $wan -s 10.73.52.2/32 -j ACCEPT; iptables -D FORWARD -i $wan -o %i -d 10.73.52.2/32 -m conntrack --ctstate ESTABLISHED,RELATED -j ACCEPT; iptables -t nat -D POSTROUTING -s 10.73.52.2/32 -o $wan -j MASQUERADE

[Peer]
PublicKey = $client_public
PresharedKey = $psk
AllowedIPs = 10.73.52.2/32
CONF
cat > /root/danish-client.conf <<CONF
[Interface]
PrivateKey = $client_private
Address = 10.73.52.2/32, fd73:52::2/128
DNS = 1.1.1.1, 1.0.0.1

[Peer]
PublicKey = $server_public
PresharedKey = $psk
Endpoint = $endpoint:51820
AllowedIPs = 0.0.0.0/0, ::/0
PersistentKeepalive = 25
CONF
printf 'net.ipv4.ip_forward=1\n' > /etc/sysctl.d/90-danish-vpn.conf
sysctl -p /etc/sysctl.d/90-danish-vpn.conf
systemctl enable --now wg-quick@danish
wg show danish
printf '\nPrivate client profile: /root/danish-client.conf. Allow UDP 51820 in cloud firewall. Never commit keys. IPv6 egress is not supported.\n'
