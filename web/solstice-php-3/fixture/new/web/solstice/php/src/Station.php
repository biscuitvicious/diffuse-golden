<?php

declare(strict_types=1);

namespace Solstice\Observatory;

enum Region: string
{
    case North = 'north';
    case South = 'south';
    case Equatorial = 'equatorial';

    /** @return string Human-readable label for this region. */
    public function label(): string
    {
        return match ($this) {
            self::North => 'Northern Hemisphere',
            self::South => 'Southern Hemisphere',
            self::Equatorial => 'Equatorial Belt',
        };
    }
}

readonly class Station
{
    /**
     * @param string $code Unique station slug.
     * @param float $latitude Degrees north of equator.
     * @param float $longitude Degrees east of prime meridian.
     * @return void
     */
    public function __construct(
        public string $code,
        public string $name,
        public Region $region,
        public float $latitude,
        public float $longitude,
        public int $elevationMeters = 0,
        public bool $active = true,
        public ?string $alias = null,
    ) {
    }

    /**
     * @param string $fallback Default display label.
     * @return string Formatted station title.
     */
    public function displayLabel(string $fallback = 'Unnamed'): string
    {
        $short = $this->alias?->trim() ?? $fallback;
        return sprintf('%s (%s)', $this->name !== '' ? $this->name : $short, $this->region->value);
    }

    public function formatSummary(): string
    {
        $status = $this->active ? 'online' : 'standby';
        return <<<INFO
Station {$this->code}: {$this->name} [{$status}] at {$this->elevationMeters} m
INFO;
    }

    public function hasFlag(int $mask = TelemetryExporter::FLAG_MASK): bool
    {
        return ($this->elevationMeters & $mask) !== 0;
    }
}
