<?php

namespace App\Services;

use App\Cache;
use Exception;
use GuzzleHttp\Client;

class JikanService
{
	private static ?Client $client = null;

	public static function getClient(): Client
	{
		if (self::$client === null) {
			self::$client = new Client([
				'base_uri' => 'https://api.jikan.moe/v4/',
				'timeout'  => 15.0,
				'headers'  => [
					'User-Agent' => 'cljs-php-jikan-poc/1.0 (+https://github.com/adaiasmagdiel/cljs-php-jikan-poc)',
					'Accept'     => 'application/json',
				]
			]);
		}

		return self::$client;
	}

	public static function search(string $query, int $page): array
	{
		if (strlen($query) < 3) {
			throw new Exception("Search query must be at least 3 characters long.");
		}

		if ($page <= 0) {
			throw new Exception("Page must be a positive integer.");
		}

		$lowerQ = strtolower($query);
		$data = Cache::remember("anime_search_{$lowerQ}_{$page}", function () use ($query, $page) {
			$client = self::getClient();
			$response = $client->get('anime', [
				"query" => [
					"sfw" => true,
					"q" => $query,
					"page" => $page,
					"type" => "tv"
				]
			]);

			return json_decode($response->getBody(), true);
		}, Cache::HOUR * 24);

		return $data;
	}

	public static function recommendations(array $ids): array
	{
		if (count($ids) > 5) {
			throw new Exception("The recommendations method accepts a maximum of 5 IDs.");
		}

		foreach ($ids as $id) {
			if ($id <= 0) {
				throw new Exception("Id must be a positive integer.");
			}
		}

		$data = [];
		foreach ($ids as $id) {
			$result = Cache::remember("anime_recommendations_{$id}", function () use ($id) {
				try {
					$client = self::getClient();
					$response = $client->get("anime/$id/recommendations");
					$json = json_decode($response->getBody(), true);

					$recs = $json['data'] ?? [];

					usort($recs, fn($a, $b) => ($b['votes'] ?? 0) <=> ($a['votes'] ?? 0));

					return array_slice($recs, 0, 5);
				} catch (Exception $e) {
					return [];
				}
			}, Cache::HOUR);

			if (!empty($result) && is_array($result)) {
				array_push($data, ...$result);
			}
		}

		$uniqueData = [];
		foreach ($data as $item) {
			$malId = $item['entry']['mal_id'] ?? null;
			if ($malId && !isset($uniqueData[$malId])) {
				$uniqueData[$malId] = $item;
			}
		}
		$data = array_values($uniqueData);

		return $data;
	}
}
