/**
 * Copyright 2024 University of Oulu
 * Authors:
 *   Elmeri Uotila <roope.uotila@oulu.fi>
 * @modified in Spring 2025 by Anna LaValle and Elmeri Uotila
 */

#include "pnglayer.h"

PNGLayer::PNGLayer(size_t x, size_t y, const Vector2& position, const Vector2& scale, const RGBAPixel& color, const std::string& name) 
						: PNG(x, y), position_(position), scale_(scale), color_(color), name_(name) {
	// TODO Initialize the pixels transparent so when drawing shapes, the background is transparent
	// Your code here
	for (size_t xi = 0; xi < width(); xi++) {
		for (size_t yi = 0; yi < height(); yi++) {
			RGBAPixel& pixel = (*this)(xi, yi);
			pixel.red = 255;
			pixel.green = 255;
			pixel.blue = 255;
			pixel.alpha = 0;
		}
	}
}

RGBAPixel PNGLayer::getBlendedPixel(size_t x, size_t y) const{
	RGBAPixel copy = (*this)(x,y);

	// TODO Blend the pixel with color_
	// Multiply the colors per channel and divide by 255
	// Result should be stored in a copy so we don't modify the original PNG
	// This way the color can be easily changed later
	
	// Your code here
	copy.red = (color_.red * copy.red) / 255;
	copy.green = (color_.green * copy.green) / 255;
	copy.blue = (color_.blue * copy.blue) / 255;
	copy.alpha = (color_.alpha * copy.alpha) / 255;
	return copy;
}

std::string PNGLayer::getName() const {
	return name_;
}

const Vector2& PNGLayer::getPosition() const{
	return position_;
}

const Vector2& PNGLayer::getScale() const{
	return scale_;
}

void PNGLayer::SetPosition(const Vector2& pos){
	position_ = pos;
}