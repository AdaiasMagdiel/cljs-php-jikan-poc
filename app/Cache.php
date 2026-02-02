<?php

namespace App;

/**
 * A dead-simple File Cache Helper.
 */
class Cache
{
    // Time constants for better readability
    const SECOND = 1;
    const MINUTE = 60 * self::SECOND;
    const HOUR   = 60 * self::MINUTE;
    const DAY    = 24 * self::HOUR;

    private static string $dir = ROOT_DIR . '/cache/';

    /**
     * Get a cached value or execute the action to store and return it.
     * * @param string $key Unique identifier for the cache
     * @param callable $action The logic to fetch data if cache fails
     * @param int $ttl Time to live in seconds (default 1 hour)
     * @return mixed
     */
    public static function remember(string $key, callable $action, int $ttl = self::HOUR): mixed
    {
        self::ensureCacheDirectoryExists();

        $path = self::getFilePath($key);

        if (file_exists($path) && (time() - filemtime($path) < $ttl)) {
            return json_decode(file_get_contents($path), true);
        }

        $data = $action();

        if ($data !== null) {
            self::set($key, $data);
        }

        return $data;
    }

    /**
     * Store data in the cache.
     */
    private static function set(string $key, mixed $value): void
    {
        file_put_contents(self::getFilePath($key), json_encode($value, JSON_PRETTY_PRINT), LOCK_EX);
    }

    /**
     * Resolve the full path for a cache key.
     */
    private static function getFilePath(string $key): string
    {
        return self::$dir . sha1($key) . '.json';
    }

    /**
     * Ensure the cache directory is available and writable.
     */
    private static function ensureCacheDirectoryExists(): void
    {
        if (!is_dir(self::$dir)) {
            mkdir(self::$dir, 0755, true);
        }
    }
}
