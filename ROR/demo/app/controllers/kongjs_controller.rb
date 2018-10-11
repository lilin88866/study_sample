class KongjsController < ApplicationController
    def index
    @kongjs = Kongj.all
    end
end
