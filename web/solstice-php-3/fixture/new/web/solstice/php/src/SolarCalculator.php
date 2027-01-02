<?php

declare(strict_types=1);

namespace Solstice\Observatory;

use Attribute;
use Override;

# Custom route attribute distinguishing `#[...]` from `#` comments.
#[Attribute(Attribute::TARGET_CLASS | Attribute::TARGET_METHOD)]
final readonly class Route
{
    /**
     * @param list<string> $methods Allowed HTTP verbs.
     */
    public function __construct(
        public string $path,
        public array $methods = ['GET'],
    ) {
    }
}

interface AltitudeProvider
{
    public function apparentElevation(Station $station): float;
}

#[Route('/api/stations', methods: ['GET'])]
final class SolarCalculator implements AltitudeProvider
{
    /** @var array<string, float|int|null> */
    private array $cache = [];

    #[Override]
    public function apparentElevation(Station $station, float|int|null $refractionBias = null): float
    {
        $bias = $refractionBias ?? 0.034;
        $key = $station->code;
        $this->cache[$key] ??= round($station->elevationMeters * 0.001 + $bias, 4);
        return (float) $this->cache[$key];
    }

    /**
     * Sort stations highest-first using arrow function and spaceship `<=>`.
     *
     * @param list<Station> $stations
     * @return list<Station>
     */
    public function rankByElevation(array $stations): array
    {
        usort(
            $stations,
            fn(Station $a, Station $b): int => $b->elevationMeters <=> $a->elevationMeters,
        );
        return $stations;
    }

    /**
     * Filter stations matching an optional region and return a summary banner.
     *
     * @param list<Station> $stations
     * @return list<Station>
     */
    public function filterByRegion(array $stations, ?Region $region = null): array
    {
        if ($region === null) {
            return $stations;
        }
        return array_values(array_filter(
            $stations,
            fn(Station $s): bool => $s->region === $region,
        ));
    }

    public function helpText(): string
    {
        return <<<'TXT'
Solstice elevation estimates include nominal atmospheric refraction.
TXT;
    }

    public function withinTolerance(float $delta): bool
    {
        return abs($delta) <= TelemetryExporter::DRIFT_TOLERANCE;
    }
}
