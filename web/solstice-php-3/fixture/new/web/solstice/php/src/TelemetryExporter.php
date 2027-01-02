<?php

declare(strict_types=1);

namespace Solstice\Observatory;

use Generator;
use RuntimeException;

interface TelemetryFormat
{
    public function formatStation(Station $station): string;
}

trait LogsTelemetry
{
    /** @var list<string> */
    private array $logEntries = [];

    protected function recordLog(string $message): void
    {
        $this->logEntries[] = sprintf('[%s] %s', __CLASS__, $message);
    }

    /** @return list<string> */
    public function logs(): array
    {
        return $this->logEntries;
    }
}

final class TelemetryExporter implements TelemetryFormat
{
    use LogsTelemetry;

    public const int MAX_BATCH = 1_000;
    public const int FLAG_MASK = 0x1F;
    public const int MODE_BITS = 0b1010;
    public const float DRIFT_TOLERANCE = 1.5e-3;

    public static function outputDirectory(): string
    {
        return __DIR__ . '/../var/exports';
    }

    public static function makeDefault(): static
    {
        return new static();
    }

    public function formatStation(Station $station): string
    {
        if ($station->code === '') {
            throw new RuntimeException('Station code must not be empty');
        }
        $escaped = addslashes($station->name);
        return sprintf("%s\t%s\t%d", $station->code, $escaped, $station->elevationMeters);
    }

    /**
     * Stream formatted lines for a batch of stations.
     *
     * @param list<Station> $stations
     * @return Generator<int, string>
     */
    public function exportLines(array $stations): Generator
    {
        if (count($stations) > self::MAX_BATCH) {
            throw new RuntimeException('Batch exceeds MAX_BATCH');
        }
        try {
            foreach ($stations as $station) {
                $line = $this->formatStation($station);
                $this->recordLog("exported \"{$station->code}\"");
                yield $line;
            }
        } catch (RuntimeException $err) {
            $this->recordLog('export failed: ' . $err->getMessage());
            throw $err;
        } finally {
            $this->recordLog('batch finalized in ' . static::outputDirectory());
        }
    }
}
