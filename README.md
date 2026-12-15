# Vector Graphic Parser

A Java Spring Boot application that converts raster images into SVG vector drawings. The conversion pipeline loads an image, converts it to grayscale, applies blur and thresholding, traces and simplifies contours, fits cubic Bezier curves, and serializes the result as SVG.

## Current capabilities

- Read raster images supported by Java's `ImageIO`.
- Convert images into a grayscale map, blur and threshold it, then trace and simplify contours.
- Fit cubic Bezier curves to the contours and generate SVG markup.
- Accept image conversion requests over HTTP and return the SVG in the response body.
- Serve an HTML API help page at the root URL (`/`).

## Requirements

- Java 17+
- Maven wrapper (recommended) or Maven 3.9+

## Run the application

```bash
./mvnw spring-boot:run
```

This starts the Spring Boot application on the default port, `8080`. Open `http://localhost:8080/` for the API help page.

### Convert an image

Send a `multipart/form-data` request to `POST /v1/vectors`. The successful response body contains SVG markup; save it with an `.svg` extension.

| Form field | Required | Description |
| --- | --- | --- |
| `image` | Yes | Raster image to convert. |
| `blur_strength` | Yes | Blur strength applied before thresholding. |
| `binary_mask_weight` | No | Offset applied to the automatically determined mask threshold. Defaults to `0`. |
| `simplfication_threshold` | Yes | Tolerance used to simplify the traced contours. The spelling is part of the current API contract. |
| `curve_tolerance` | Yes | Tolerance used when fitting curves to the contours. |

Example:

```bash
curl -X POST http://localhost:8080/v1/vectors \
	-F "image=@input.png" \
	-F "blur_strength=0" \
	-F "binary_mask_weight=0" \
	-F "simplfication_threshold=0" \
	-F "curve_tolerance=1" \
	-o output.svg
```

The API currently does not document recommended ranges for the numeric settings.

## Tests

The image-processing tests require a local raster image. Set its path in a root-level `.env` file (this file is ignored by Git):

```dotenv
test-image-path=C:/path/to/test-image.png
```

Then run:

```bash
./mvnw test
```

## Build

```bash
./mvnw package
```

## Repository conventions

For build rules, coding expectations, and merge boundaries, see [AGENTS.md](AGENTS.md).
