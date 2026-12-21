# Fleet Charging Simulator

The simulator generates deterministic, configurable fleet-charging traffic for development, integration testing, performance testing, and failure scenarios.

## Responsibilities

- Generate fleet and vehicle activity
- Generate charging requirements
- Generate telemetry
- Generate station events
- Generate realistic traffic patterns
- Execute scenario definitions
- Support deterministic random seeds

## Development

From the repository root:

```bash
cd apps/simulator
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
PYTHONPATH=src python -m simulator.main --help