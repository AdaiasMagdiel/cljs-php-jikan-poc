<?php

namespace App\Controllers;

use AdaiasMagdiel\Erlenmeyer\Request;
use AdaiasMagdiel\Erlenmeyer\Response;
use App\Services\JikanService;
use Exception;
use stdClass;

class ApiController
{
	public static function search(Request $req, Response $res, stdClass $params)
	{
		try {
			$query = $req->getQueryParam('q', '');
			if (strlen($query) < 3) {
				throw new Exception("Search query must be at least 3 characters long.");
			}

			$page = max(1, (int) $req->getQueryParam('page', 1));

			return $res->withJson([
				"jikan" => JikanService::search($query, $page)
			]);
		} catch (Exception $e) {
			return $res->withError(400, $e->getMessage());
		}
	}

	public static function recommendations(Request $req, Response $res, stdClass $params)
	{
		try {
			$rawIds = $req->getQueryParam('id', '');
			$ids = array_filter(explode(',', $rawIds));
			$ids = array_map(fn($item) => (int) trim($item), $ids);

			if (empty($ids)) {
				throw new Exception("Query param 'id' must contain at least one valid numeric ID.");
			}

			$ids = array_unique($ids);

			return $res->withJson([
				"jikan" => JikanService::recommendations($ids)
			]);
		} catch (Exception $e) {
			return $res->withError(400, $e->getMessage());
		}
	}
}
