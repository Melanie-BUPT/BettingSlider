FROM eclipse-temurin:21-jdk

# Install necessary packages for GUI support and development
RUN apt-get update && apt-get install -y \
    libxext6 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    libxrandr2 \
    libxcursor1 \
    libxinerama1 \
    libxdamage1 \
    libxfixes3 \
    libxss1 \
    fonts-dejavu-core \
    libfreetype6 \
    fontconfig \
    && rm -rf /var/lib/apt/lists/*

# Set up working directory
WORKDIR /app

# Copy source code
COPY . .

# Set environment for X11 forwarding
ENV DISPLAY=:0

# Default to bash shell for development
CMD ["/bin/bash"]