# Sensor Simulator

## Prerequisites
Install libcurl development headers:

```bash
sudo apt-get install libcurl4-openssl-dev
```

## Build

```bash
make build
```

## Run

```bash
make run
```

## Output

The simulator prints timestamped readings for six sensors across two lines every 10 seconds and POSTs them to the backend API.
