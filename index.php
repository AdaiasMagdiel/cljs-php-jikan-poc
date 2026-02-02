<?php

use AdaiasMagdiel\Erlenmeyer\App;
use AdaiasMagdiel\Erlenmeyer\Request;
use AdaiasMagdiel\Erlenmeyer\Response;
use App\Controllers\ApiController;

require_once __DIR__ . '/vendor/autoload.php';

$app = new App();
$app->addMiddleware(function (Request $req, Response $res, callable $next, stdClass $params) {
    if (isDev()) {
        $res = $res->setCORS([
            "origin" => "http://localhost:8080",
            "methods" => "GET,POST,OPTIONS",
            "headers" => "Content-Type,Authorization",
            "credentials" => true
        ]);

        if ($req->getMethod() === 'OPTIONS') {
            return $res->setStatusCode(204);
        }
    }

    return $next($req, $res, $params);
});

// === Index
$app->get('/', function (Request $req, Response $res, stdClass $params) {
    $html = file_get_contents(ROOT_DIR . '/public/index.html');
    return $res->withHtml($html);
});

// === API ===
$app->get('/api/search', [ApiController::class, 'search']);
$app->get('/api/recommendations', [ApiController::class, 'recommendations']);

$app->run();
