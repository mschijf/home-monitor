import argparse
import json
import tinytuya

def main():
    # 1. Stel de verwachte parameters in
    parser = argparse.ArgumentParser(description="Haal status op van een Tuya slimme stekker.")
    parser.add_argument("--id", required=True, help="Device ID van de stekker")
    parser.add_argument("--ip", required=True, help="IP-adres van de stekker")
    parser.add_argument("--key", required=True, help="Local key van de stekker")
    parser.add_argument("--version", type=float, default=3.3, help="Tuya protocol versie (standaard 3.3)")

    args = parser.parse_args()

    # 2. Maak verbinding met de meegegeven parameters
    d = tinytuya.OutletDevice(args.id, args.ip, args.key)
    d.set_version(args.version)

    # 3. Haal status op en print als JSON (zodat Kotlin het kan uitlezen)
    data = d.status()
    print(json.dumps(data))

if __name__ == "__main__":
    main()
