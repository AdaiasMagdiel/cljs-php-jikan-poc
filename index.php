<?php

use AdaiasMagdiel\Erlenmeyer\App;
use App\Controllers\ApiController;

require_once __DIR__ . '/vendor/autoload.php';

$app = new App();

// === API ===
$app->get('/api/search', [ApiController::class, 'search']);
$app->get('/api/recommendations', [ApiController::class, 'recommendations']);

$app->run();
