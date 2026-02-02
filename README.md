# cljs-php-jikan-poc

A Proof of Concept (PoC) exploring the integration of **ClojureScript** for modern reactive frontends and **PHP** as a robust backend/API layer with caching capabilities.

The project consumes the [Jikan API](https://jikan.moe/) (Unofficial MyAnimeList API) to demonstrate data fetching, state management in CLJS, and server-side optimization in PHP.

**Live demo:**  
A demo can be accessed at: [https://cljs-php-jikan-poc.adaiasmagdiel.com/](https://cljs-php-jikan-poc.adaiasmagdiel.com/)

## Tech Stack Objectives

- **Frontend:** [ClojureScript](https://clojurescript.org/) - Leveraging functional programming and REPL-driven development.
- **Backend:** [PHP 8.2+](https://www.php.net/) - Serving the static CLJS builds and providing a proxy API layer.
- **Caching:** Server-side caching of Jikan API responses to respect rate limits and improve performance.
- **Integration:** Demonstrating how to serve a compiled CLJS SPA (Single Page Application) through a PHP-based environment.

## Key Features

- **Vibe-based Recommender:** Suggests anime based on genre and theme similarity.
- **API Proxy:** A PHP middleware that handles requests to Jikan, injecting headers and managing local cache.

## Getting Started

### Prerequisites

- **PHP 8.2+** (Backend runtime)
- **Composer** (PHP package manager)
- **Node.js & npm** (Frontend runtime and package manager)
- **Java JDK 11+** (Required by Shadow-CLJS to compile ClojureScript)

### Installation

1. Clone the repository:

```bash
git clone https://github.com/adaiasmagdiel/cljs-php-jikan-poc.git
```

2. Install PHP dependencies:

```bash
composer install
```

3. Install Frontend dependencies:

```bash
cd frontend
npm install
```

### Development

1. Start the development environment. It will run the PHP development server, shadow-cljs watch, and tailwindcss watch compiler simultaneously using `concurrently`:

```bash
cd frontend
npm run dev
```

### Production

1. **Build the project:**
   Run the following command to compile the ClojureScript production build, and prepare the `public/` directory:

```bash
composer run build
```

2. **Deploy:**
   After the build, the root `public/` folder will contain the HTML entry point and the compiled assets. **[Erlenmeyer](https://github.com/adaiasmagdiel/erlenmeyer)** will automatically handle serving the `public/index.html`.

## Server Configuration (Optional)

By default, you can run this project using the **PHP built-in server**. However, if you wish to deploy it using a dedicated web server, reference configurations are provided in the `config/` directory:

- **Apache:** Reference `apache.htaccess` to handle routing and asset mapping.
- **Nginx:** A stub `nginx-site.conf` for virtual host configuration.

> [!TIP]
> These are provided for study purposes only. You don't need them to run the project locally.

## License

This project is licensed under the **MIT License**. See [LICENSE](LICENSE) file for details.
