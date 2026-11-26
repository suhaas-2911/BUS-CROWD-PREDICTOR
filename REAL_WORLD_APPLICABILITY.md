# Real-World Applicability and Data Availability

## What the prototype demonstrates

Bus Crowd Predictor demonstrates a possible workflow for estimating bus crowd levels before a commuter travels. It uses route information, travel time, day of week, weather, boarding-stop weighting and historical crowd patterns to produce an estimate and compare alternative departures.

## Current data availability

The submitted implementation is a prototype. It loads predefined demonstration records and uses simulated/demo telemetry where applicable. It does **not** connect to an official RTC database, a live bus GPS/tracking feed or onboard automatic passenger-counting (APC) sensors.

We should not assume that every RTC bus or depot exposes these data sources through an accessible interface. Availability, coverage and permission to use operational data would need to be confirmed with the relevant transport authority.

Therefore:
- The model output is an estimate based on the prototype's configured inputs and sample data.
- Simulated telemetry is for demonstration only and must be labelled as simulated.
- The application does not claim to display verified real-time passenger counts.
- The current dataset and model parameters have not been validated against a representative live RTC dataset.

## How it could be used in a real deployment

If suitable data access becomes available, the prototype could be extended in stages:

1. **Timetable and route integration:** import approved route, stop and scheduled departure information from the transport operator.
2. **Historical passenger data:** collect anonymized boarding/alighting or occupancy observations over time and store them in a persistent database.
3. **Passenger-count inputs:** where buses have compatible APC equipment, consume authorized passenger-count readings through an agreed API or data feed. If such devices are unavailable, continue with clearly labelled estimates based on available historical and timetable data.
4. **Fleet/location information:** integrate an authorized GPS or fleet-management feed if the operator provides one.
5. **Model calibration:** compare predictions with observed passenger counts, measure error and adjust the model using representative data.
6. **Production operation:** add secure authentication, access controls, monitoring, backups, deployment infrastructure and operational support.

## Deployment status

The current project can be run locally as a demonstration using the supplied launcher. It is not yet a production service for public RTC use. Production deployment would require data agreements, persistent storage, security hardening, performance testing and operational integration.

## Honest project statement for evaluation

"Our project is a working prototype that demonstrates the prediction and Smart Pick workflow. Since our current implementation does not have an authorized live RTC passenger-data feed or onboard sensor integration, we use predefined sample data and simulated telemetry for demonstration. In a real deployment, the same workflow could consume available schedules, historical passenger records and authorized passenger-count or fleet data. We would first validate data availability with the transport operator and calibrate the model against actual observations."
